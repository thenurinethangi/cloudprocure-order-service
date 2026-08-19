package com.cloudprocure.order.service;

import com.cloudprocure.order.client.ProcurementClient;
import com.cloudprocure.order.client.SupplierClient;
import com.cloudprocure.order.client.dto.ApprovedPurchaseRequest;
import com.cloudprocure.order.client.dto.ApprovedPurchaseRequestItem;
import com.cloudprocure.order.client.dto.ActiveSupplier;
import com.cloudprocure.order.domain.ProcurementSyncStatus;
import com.cloudprocure.order.domain.PurchaseOrder;
import com.cloudprocure.order.dto.CreateOrderRequest;
import com.cloudprocure.order.dto.OrderCreationResult;
import com.cloudprocure.order.exception.BusinessRuleException;
import com.cloudprocure.order.repository.PurchaseOrderRepository;
import com.cloudprocure.order.activity.ActivityPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderApplicationServiceTest {
    private static final Instant NOW = Instant.parse("2026-08-18T05:00:00Z");
    @Mock PurchaseOrderRepository repository;
    @Mock ProcurementClient procurementClient;
    @Mock SupplierClient supplierClient;
    @Mock OrderNumberGenerator orderNumberGenerator;
    @Mock ReceiptNumberGenerator receiptNumberGenerator;
    @Mock ActorProvider actorProvider;
    @Mock ActivityPublisher activityPublisher;
    private OrderApplicationService service;

    @BeforeEach
    void setUp() {
        service = new OrderApplicationService(repository, procurementClient, supplierClient, orderNumberGenerator,
                receiptNumberGenerator, actorProvider, Clock.fixed(NOW, ZoneOffset.UTC), activityPublisher);
    }

    @Test
    void callbackFailureAfterPersistenceStillReturnsCreatedAndPending() {
        UUID requestId = UUID.randomUUID();
        UUID supplierId = UUID.randomUUID();
        when(repository.findByPurchaseRequestId(requestId)).thenReturn(Optional.empty());
        when(procurementClient.getApproved(requestId)).thenReturn(approvedRequest(requestId, supplierId));
        when(supplierClient.getActive(supplierId)).thenReturn(new ActiveSupplier(supplierId, "TECH-001", "TechSource Lanka", "ACTIVE"));
        when(orderNumberGenerator.next()).thenReturn("PO-2026-000001");
        when(actorProvider.currentActorEmail()).thenReturn("officer@example.com");
        when(repository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));
        org.mockito.Mockito.doThrow(new RuntimeException("temporary outage"))
                .when(procurementClient).markOrdered(requestId);

        OrderCreationResult result = service.create(new CreateOrderRequest(
                requestId, supplierId, LocalDate.of(2026, 9, 30)));

        assertThat(result.created()).isTrue();
        assertThat(result.order().procurementSyncStatus()).isEqualTo(ProcurementSyncStatus.PENDING);
        assertThat(result.order().supplierNameSnapshot()).isEqualTo("TechSource Lanka");
    }

    @Test
    void repeatedCreateReturnsExistingOrderWithoutAnotherCrossServiceValidation() {
        PurchaseOrder existing = existingOrder();
        when(repository.findByPurchaseRequestId(existing.getPurchaseRequestId())).thenReturn(Optional.of(existing));

        OrderCreationResult result = service.create(new CreateOrderRequest(existing.getPurchaseRequestId(),
                existing.getSupplierId(), LocalDate.of(2026, 9, 30)));

        assertThat(result.created()).isFalse();
        assertThat(result.order().id()).isEqualTo(existing.getId());
    }

    @Test
    void selectedSupplierMustMatchOrderRequest() {
        UUID requestId = UUID.randomUUID();
        UUID selectedSupplier = UUID.randomUUID();
        when(repository.findByPurchaseRequestId(requestId)).thenReturn(Optional.empty());
        when(procurementClient.getApproved(requestId)).thenReturn(approvedRequest(requestId, selectedSupplier));

        assertThatThrownBy(() -> service.create(new CreateOrderRequest(
                requestId, UUID.randomUUID(), LocalDate.of(2026, 9, 30))))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("selected supplier");
    }

    @Test
    void concurrentDuplicateCreationReturnsWinner() {
        UUID requestId = UUID.randomUUID();
        UUID supplierId = UUID.randomUUID();
        PurchaseOrder winner = PurchaseOrder.create(UUID.randomUUID(), "PO-2026-000010", requestId, supplierId,
                "TechSource Lanka", "TECH-001", "LKR", LocalDate.of(2026, 9, 30), "officer@example.com",
                List.of(new com.cloudprocure.order.domain.OrderItemSnapshot(UUID.randomUUID(), "Laptop",
                        BigDecimal.ONE, "EA", new BigDecimal("1200.00"))), NOW);
        when(repository.findByPurchaseRequestId(requestId)).thenReturn(Optional.empty(), Optional.of(winner));
        when(procurementClient.getApproved(requestId)).thenReturn(approvedRequest(requestId, supplierId));
        when(supplierClient.getActive(supplierId)).thenReturn(new ActiveSupplier(supplierId, "TECH-001", "TechSource Lanka", "ACTIVE"));
        when(orderNumberGenerator.next()).thenReturn("PO-2026-000011");
        when(actorProvider.currentActorEmail()).thenReturn("officer@example.com");
        when(repository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("unique request"));

        OrderCreationResult result = service.create(new CreateOrderRequest(requestId, supplierId,
                LocalDate.of(2026, 9, 30)));

        assertThat(result.created()).isFalse();
        assertThat(result.order().id()).isEqualTo(winner.getId());
    }

    private ApprovedPurchaseRequest approvedRequest(UUID requestId, UUID supplierId) {
        return new ApprovedPurchaseRequest(requestId, "APPROVED", supplierId, "LKR",
                List.of(new ApprovedPurchaseRequestItem(UUID.randomUUID(), "Laptop", new BigDecimal("2"),
                        "EA", new BigDecimal("1200.00"))));
    }

    private PurchaseOrder existingOrder() {
        return PurchaseOrder.create(UUID.randomUUID(), "PO-2026-000009", UUID.randomUUID(), UUID.randomUUID(),
                "TechSource Lanka", "TECH-001", "LKR", LocalDate.of(2026, 9, 30), "officer@example.com",
                List.of(new com.cloudprocure.order.domain.OrderItemSnapshot(UUID.randomUUID(), "Laptop",
                        BigDecimal.ONE, "EA", new BigDecimal("1200.00"))), NOW);
    }
}
