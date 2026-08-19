package com.cloudprocure.order.domain;

import com.cloudprocure.order.exception.BusinessRuleException;
import com.cloudprocure.order.exception.InvalidTransitionException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "purchase_orders")
public class PurchaseOrder {
    @Id private UUID id;
    @Column(name = "po_number", nullable = false, unique = true, length = 40) private String poNumber;
    @Column(name = "purchase_request_id", nullable = false, unique = true) private UUID purchaseRequestId;
    @Column(name = "supplier_id", nullable = false) private UUID supplierId;
    @Column(name = "supplier_name_snapshot", nullable = false, length = 250) private String supplierNameSnapshot;
    @Column(name = "supplier_code_snapshot", nullable = false, length = 40) private String supplierCodeSnapshot;
    @Column(nullable = false, length = 3) private String currency;
    @Column(name = "total_amount", nullable = false, precision = 19, scale = 2) private BigDecimal totalAmount;
    @Column(name = "expected_delivery_date", nullable = false) private LocalDate expectedDeliveryDate;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private PurchaseOrderStatus status;
    @Enumerated(EnumType.STRING) @Column(name = "procurement_sync_status", nullable = false, length = 20)
    private ProcurementSyncStatus procurementSyncStatus;
    @Column(name = "created_by", nullable = false, length = 254) private String createdBy;
    @Column(name = "issued_by", length = 254) private String issuedBy;
    @Column(name = "acknowledged_by", length = 254) private String acknowledgedBy;
    @Column(name = "cancelled_by", length = 254) private String cancelledBy;
    @Column(name = "closed_by", length = 254) private String closedBy;
    @Column(name = "cancellation_reason", length = 1000) private String cancellationReason;
    @Column(name = "issued_at") private Instant issuedAt;
    @Column(name = "acknowledged_at") private Instant acknowledgedAt;
    @Column(name = "closed_at") private Instant closedAt;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    @Version private long version;
    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC") private final List<PurchaseOrderItem> items = new ArrayList<>();
    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("receivedAt ASC") private final List<GoodsReceipt> goodsReceipts = new ArrayList<>();

    protected PurchaseOrder() {
    }

    public static PurchaseOrder create(UUID id, String poNumber, UUID purchaseRequestId, UUID supplierId,
                                       String supplierName, String supplierCode, String currency,
                                       LocalDate expectedDeliveryDate, String createdBy,
                                       List<OrderItemSnapshot> itemSnapshots, Instant now) {
        if (itemSnapshots == null || itemSnapshots.isEmpty()) {
            throw new BusinessRuleException("A purchase order needs at least one item");
        }
        PurchaseOrder order = new PurchaseOrder();
        order.id = id;
        order.poNumber = required(poNumber, "PO number");
        order.purchaseRequestId = Objects.requireNonNull(purchaseRequestId);
        order.supplierId = Objects.requireNonNull(supplierId);
        order.supplierNameSnapshot = required(supplierName, "Supplier name snapshot");
        order.supplierCodeSnapshot = required(supplierCode, "Supplier code snapshot");
        order.currency = required(currency, "Currency").toUpperCase();
        order.expectedDeliveryDate = Objects.requireNonNull(expectedDeliveryDate);
        order.createdBy = required(createdBy, "Created by").toLowerCase();
        order.status = PurchaseOrderStatus.CREATED;
        order.procurementSyncStatus = ProcurementSyncStatus.PENDING;
        order.createdAt = now;
        order.updatedAt = now;
        for (OrderItemSnapshot snapshot : itemSnapshots) {
            order.items.add(PurchaseOrderItem.create(UUID.randomUUID(), order, snapshot));
        }
        order.totalAmount = order.items.stream().map(PurchaseOrderItem::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        return order;
    }

    public void issue(String actor, Instant now) {
        require(PurchaseOrderStatus.CREATED, "issue");
        status = PurchaseOrderStatus.ISSUED;
        issuedBy = required(actor, "Issued by");
        issuedAt = now;
        updatedAt = now;
    }

    public void acknowledge(String actor, Instant now) {
        require(PurchaseOrderStatus.ISSUED, "acknowledge");
        status = PurchaseOrderStatus.ACKNOWLEDGED;
        acknowledgedBy = required(actor, "Acknowledged by");
        acknowledgedAt = now;
        updatedAt = now;
    }

    public GoodsReceipt recordReceipt(UUID receiptId, String receiptNumber, String receivedBy, Instant receivedAt,
                                      String notes, List<ReceiptEntry> entries) {
        if (status != PurchaseOrderStatus.ACKNOWLEDGED && status != PurchaseOrderStatus.PARTIALLY_RECEIVED) {
            throw new InvalidTransitionException("Cannot receive goods when purchase order status is " + status);
        }
        if (entries == null || entries.isEmpty()) throw new BusinessRuleException("A receipt needs at least one item");
        Set<UUID> seen = new HashSet<>();
        for (ReceiptEntry entry : entries) {
            if (!seen.add(entry.purchaseOrderItemId())) {
                throw new BusinessRuleException("A receipt cannot repeat the same order item");
            }
            PurchaseOrderItem item = item(entry.purchaseOrderItemId());
            if (!item.canReceive(entry.quantityReceived())) {
                throw new BusinessRuleException("Received quantity must be positive and cannot exceed the remaining quantity");
            }
        }
        for (ReceiptEntry entry : entries) item(entry.purchaseOrderItemId()).receive(entry.quantityReceived());
        GoodsReceipt receipt = GoodsReceipt.create(receiptId, receiptNumber, this,
                required(receivedBy, "Received by"), receivedAt, notes, entries);
        goodsReceipts.add(receipt);
        status = items.stream().allMatch(PurchaseOrderItem::isFullyReceived)
                ? PurchaseOrderStatus.RECEIVED : PurchaseOrderStatus.PARTIALLY_RECEIVED;
        updatedAt = receivedAt;
        return receipt;
    }

    public void close(String actor, Instant now) {
        require(PurchaseOrderStatus.RECEIVED, "close");
        status = PurchaseOrderStatus.CLOSED;
        closedBy = required(actor, "Closed by");
        closedAt = now;
        updatedAt = now;
        procurementSyncStatus = ProcurementSyncStatus.PENDING;
    }

    public void cancel(String actor, String reason, Instant now) {
        if (status != PurchaseOrderStatus.CREATED && status != PurchaseOrderStatus.ISSUED
                && status != PurchaseOrderStatus.ACKNOWLEDGED) {
            throw new InvalidTransitionException("Cannot cancel a purchase order in status " + status);
        }
        cancellationReason = required(reason, "Cancellation reason");
        cancelledBy = required(actor, "Cancelled by");
        status = PurchaseOrderStatus.CANCELLED;
        updatedAt = now;
    }

    public void markSynchronized() { procurementSyncStatus = ProcurementSyncStatus.SYNCED; }
    public void markSynchronizationPending() { procurementSyncStatus = ProcurementSyncStatus.PENDING; }

    private PurchaseOrderItem item(UUID id) {
        return items.stream().filter(item -> item.getId().equals(id)).findFirst()
                .orElseThrow(() -> new BusinessRuleException("Purchase order item not found"));
    }

    private void require(PurchaseOrderStatus required, String action) {
        if (status != required) throw new InvalidTransitionException(
                "Cannot " + action + " when purchase order status is " + status);
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) throw new BusinessRuleException(field + " is required");
        return value.trim();
    }

    public UUID getId() { return id; }
    public String getPoNumber() { return poNumber; }
    public UUID getPurchaseRequestId() { return purchaseRequestId; }
    public UUID getSupplierId() { return supplierId; }
    public String getSupplierNameSnapshot() { return supplierNameSnapshot; }
    public String getSupplierCodeSnapshot() { return supplierCodeSnapshot; }
    public String getCurrency() { return currency; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public LocalDate getExpectedDeliveryDate() { return expectedDeliveryDate; }
    public PurchaseOrderStatus getStatus() { return status; }
    public ProcurementSyncStatus getProcurementSyncStatus() { return procurementSyncStatus; }
    public String getCreatedBy() { return createdBy; }
    public String getIssuedBy() { return issuedBy; }
    public String getAcknowledgedBy() { return acknowledgedBy; }
    public String getCancelledBy() { return cancelledBy; }
    public String getClosedBy() { return closedBy; }
    public String getCancellationReason() { return cancellationReason; }
    public Instant getIssuedAt() { return issuedAt; }
    public Instant getAcknowledgedAt() { return acknowledgedAt; }
    public Instant getClosedAt() { return closedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public long getVersion() { return version; }
    public List<PurchaseOrderItem> getItems() { return List.copyOf(items); }
    public List<GoodsReceipt> getGoodsReceipts() { return List.copyOf(goodsReceipts); }
}
