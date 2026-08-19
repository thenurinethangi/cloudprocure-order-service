package com.cloudprocure.order.service;

import com.cloudprocure.order.activity.ActivityEvent;
import com.cloudprocure.order.activity.ActivityPublisher;
import com.cloudprocure.order.client.ProcurementClient;
import com.cloudprocure.order.client.SupplierClient;
import com.cloudprocure.order.client.dto.ActiveSupplier;
import com.cloudprocure.order.client.dto.ApprovedPurchaseRequest;
import com.cloudprocure.order.domain.OrderItemSnapshot;
import com.cloudprocure.order.domain.ProcurementSyncStatus;
import com.cloudprocure.order.domain.PurchaseOrder;
import com.cloudprocure.order.domain.PurchaseOrderStatus;
import com.cloudprocure.order.domain.ReceiptEntry;
import com.cloudprocure.order.dto.CreateGoodsReceiptRequest;
import com.cloudprocure.order.dto.CreateOrderRequest;
import com.cloudprocure.order.dto.GoodsReceiptResponse;
import com.cloudprocure.order.dto.OrderCreationResult;
import com.cloudprocure.order.dto.OrderResponse;
import com.cloudprocure.order.dto.PageResponse;
import com.cloudprocure.order.exception.BusinessRuleException;
import com.cloudprocure.order.exception.ResourceNotFoundException;
import com.cloudprocure.order.repository.PurchaseOrderRepository;
import com.cloudprocure.order.repository.PurchaseOrderSpecifications;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.Map;

@Service
public class OrderApplicationService {
    private final PurchaseOrderRepository repository;
    private final ProcurementClient procurementClient;
    private final SupplierClient supplierClient;
    private final OrderNumberGenerator orderNumberGenerator;
    private final ReceiptNumberGenerator receiptNumberGenerator;
    private final ActorProvider actorProvider;
    private final Clock clock;
    private final ActivityPublisher activityPublisher;

    public OrderApplicationService(PurchaseOrderRepository repository, ProcurementClient procurementClient,
                                   SupplierClient supplierClient, OrderNumberGenerator orderNumberGenerator,
                                   ReceiptNumberGenerator receiptNumberGenerator, ActorProvider actorProvider,
                                   Clock clock, ActivityPublisher activityPublisher) {
        this.repository = repository;
        this.procurementClient = procurementClient;
        this.supplierClient = supplierClient;
        this.orderNumberGenerator = orderNumberGenerator;
        this.receiptNumberGenerator = receiptNumberGenerator;
        this.actorProvider = actorProvider;
        this.clock = clock;
        this.activityPublisher = activityPublisher;
    }

    public OrderCreationResult create(CreateOrderRequest createRequest) {
        return repository.findByPurchaseRequestId(createRequest.purchaseRequestId())
                .map(existing -> new OrderCreationResult(OrderResponse.withoutReceipts(existing), false))
                .orElseGet(() -> createNew(createRequest));
    }

    private OrderCreationResult createNew(CreateOrderRequest createRequest) {
        ApprovedPurchaseRequest request = procurementClient.getApproved(createRequest.purchaseRequestId());
        if (!"APPROVED".equals(request.status())) {
            throw new BusinessRuleException("Purchase request must be approved before order creation");
        }
        if (!createRequest.supplierId().equals(request.selectedSupplierId())) {
            throw new BusinessRuleException("Order supplier must match the purchase request selected supplier");
        }
        if (request.items() == null || request.items().isEmpty()) {
            throw new BusinessRuleException("Approved purchase request must contain at least one item");
        }
        ActiveSupplier supplier = supplierClient.getActive(createRequest.supplierId());
        if (!"ACTIVE".equals(supplier.status())) {
            throw new BusinessRuleException("Purchase orders require an active supplier");
        }
        List<OrderItemSnapshot> snapshots = request.items().stream()
                .map(item -> new OrderItemSnapshot(item.id(), item.description(), item.quantity(), item.unit(),
                        item.estimatedUnitPrice()))
                .toList();
        PurchaseOrder order = PurchaseOrder.create(UUID.randomUUID(), orderNumberGenerator.next(), request.id(),
                supplier.id(), supplier.name(), supplier.code(), request.currency(), createRequest.expectedDeliveryDate(),
                actorProvider.currentActorEmail(), snapshots, clock.instant());
        try {
            repository.saveAndFlush(order);
        } catch (DataIntegrityViolationException duplicateRace) {
            PurchaseOrder winner = repository.findByPurchaseRequestId(createRequest.purchaseRequestId())
                    .orElseThrow(() -> duplicateRace);
            return new OrderCreationResult(OrderResponse.withoutReceipts(winner), false);
        }
        synchronizeOrdered(order);
        publish(order, "PURCHASE_ORDER_CREATED", "Purchase order created");
        return new OrderCreationResult(OrderResponse.withoutReceipts(order), true);
    }

    @Transactional(readOnly = true)
    public OrderResponse get(UUID id) {
        return OrderResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> list(PurchaseOrderStatus status, UUID supplierId, UUID purchaseRequestId,
                                            String poNumber, Instant createdFrom, Instant createdTo,
                                            Pageable pageable) {
        Specification<PurchaseOrder> specification = Specification
                .<PurchaseOrder>unrestricted()
                .and(PurchaseOrderSpecifications.status(status))
                .and(PurchaseOrderSpecifications.supplier(supplierId))
                .and(PurchaseOrderSpecifications.request(purchaseRequestId))
                .and(PurchaseOrderSpecifications.poNumber(poNumber))
                .and(PurchaseOrderSpecifications.createdFrom(createdFrom))
                .and(PurchaseOrderSpecifications.createdTo(createdTo));
        return PageResponse.from(repository.findAll(specification, pageable).map(OrderResponse::from));
    }

    @Transactional
    public OrderResponse issue(UUID id) {
        PurchaseOrder order = find(id);
        order.issue(actorProvider.currentActorEmail(), clock.instant());
        publish(order, "PURCHASE_ORDER_ISSUED", "Purchase order issued");
        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse acknowledge(UUID id) {
        PurchaseOrder order = find(id);
        order.acknowledge(actorProvider.currentActorEmail(), clock.instant());
        publish(order, "PURCHASE_ORDER_ACKNOWLEDGED", "Purchase order acknowledged");
        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse cancel(UUID id, String reason) {
        PurchaseOrder order = find(id);
        order.cancel(actorProvider.currentActorEmail(), reason, clock.instant());
        publish(order, "PURCHASE_ORDER_CANCELLED", "Purchase order cancelled");
        return OrderResponse.from(order);
    }

    @Transactional
    public GoodsReceiptResponse recordReceipt(UUID id, CreateGoodsReceiptRequest request) {
        PurchaseOrder order = find(id);
        Instant receivedAt = request.receivedAt() == null ? clock.instant() : request.receivedAt();
        List<ReceiptEntry> entries = request.items().stream()
                .map(item -> new ReceiptEntry(item.purchaseOrderItemId(), item.quantityReceived(), item.notes()))
                .toList();
        GoodsReceiptResponse receipt = GoodsReceiptResponse.from(order.recordReceipt(UUID.randomUUID(), receiptNumberGenerator.next(),
                actorProvider.currentActorEmail(), receivedAt, request.notes(), entries));
        publish(order, "GOODS_RECEIPT_RECORDED", "Goods receipt recorded");
        return receipt;
    }

    @Transactional(readOnly = true)
    public List<GoodsReceiptResponse> receipts(UUID id) {
        return find(id).getGoodsReceipts().stream().map(GoodsReceiptResponse::from).toList();
    }

    @Transactional
    public OrderResponse close(UUID id) {
        PurchaseOrder order = find(id);
        order.close(actorProvider.currentActorEmail(), clock.instant());
        synchronizeCompleted(order);
        publish(order, "PURCHASE_ORDER_CLOSED", "Purchase order closed");
        return OrderResponse.from(order);
    }

    void retrySynchronization(PurchaseOrder order) {
        if (order.getProcurementSyncStatus() != ProcurementSyncStatus.PENDING) return;
        if (order.getStatus() == PurchaseOrderStatus.CLOSED) synchronizeCompleted(order);
        else synchronizeOrdered(order);
    }

    private void synchronizeOrdered(PurchaseOrder order) {
        try {
            procurementClient.markOrdered(order.getPurchaseRequestId());
            order.markSynchronized();
            repository.save(order);
        } catch (RuntimeException exception) {
            order.markSynchronizationPending();
            repository.save(order);
        }
    }

    private void synchronizeCompleted(PurchaseOrder order) {
        try {
            procurementClient.markOrdered(order.getPurchaseRequestId());
            procurementClient.markCompleted(order.getPurchaseRequestId());
            order.markSynchronized();
            repository.save(order);
        } catch (RuntimeException exception) {
            order.markSynchronizationPending();
            repository.save(order);
        }
    }

    private PurchaseOrder find(UUID id) {
        return repository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found"));
    }

    private void publish(PurchaseOrder order, String eventType, String summary) {
        activityPublisher.publish(new ActivityEvent(UUID.randomUUID(), "order-service", eventType, "PURCHASE_ORDER",
                order.getId().toString(), actorProvider.currentActorEmail(), summary,
                Map.of("poNumber", order.getPoNumber(), "status", order.getStatus().name()), clock.instant()));
    }
}
