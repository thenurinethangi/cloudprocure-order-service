package com.cloudprocure.order.domain;

import com.cloudprocure.order.exception.BusinessRuleException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Entity
@Table(name = "purchase_order_items")
public class PurchaseOrderItem {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_order_id", nullable = false)
    private PurchaseOrder purchaseOrder;
    @Column(name = "source_request_item_id", nullable = false) private UUID sourceRequestItemId;
    @Column(nullable = false, length = 500) private String description;
    @Column(nullable = false, precision = 19, scale = 4) private BigDecimal quantity;
    @Column(nullable = false, length = 30) private String unit;
    @Column(name = "unit_price", nullable = false, precision = 19, scale = 2) private BigDecimal unitPrice;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal total;
    @Column(name = "received_quantity", nullable = false, precision = 19, scale = 4)
    private BigDecimal receivedQuantity;

    protected PurchaseOrderItem() {
    }

    static PurchaseOrderItem create(UUID id, PurchaseOrder order, OrderItemSnapshot snapshot) {
        if (snapshot.quantity() == null || snapshot.quantity().signum() <= 0) {
            throw new BusinessRuleException("Order item quantity must be greater than zero");
        }
        if (snapshot.unitPrice() == null || snapshot.unitPrice().signum() < 0) {
            throw new BusinessRuleException("Order item unit price cannot be negative");
        }
        PurchaseOrderItem item = new PurchaseOrderItem();
        item.id = id;
        item.purchaseOrder = order;
        item.sourceRequestItemId = snapshot.sourceRequestItemId();
        item.description = required(snapshot.description(), "Order item description");
        item.quantity = snapshot.quantity().stripTrailingZeros();
        item.unit = required(snapshot.unit(), "Order item unit");
        item.unitPrice = snapshot.unitPrice().setScale(2, RoundingMode.HALF_UP);
        item.total = item.quantity.multiply(item.unitPrice).setScale(2, RoundingMode.HALF_UP);
        item.receivedQuantity = BigDecimal.ZERO;
        return item;
    }

    void receive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new BusinessRuleException("Received quantity must be greater than zero");
        }
        if (receivedQuantity.add(amount).compareTo(quantity) > 0) {
            throw new BusinessRuleException("Received quantity cannot exceed the remaining quantity");
        }
        receivedQuantity = receivedQuantity.add(amount).stripTrailingZeros();
    }

    boolean canReceive(BigDecimal amount) {
        return amount != null && amount.signum() > 0 && receivedQuantity.add(amount).compareTo(quantity) <= 0;
    }

    boolean isFullyReceived() {
        return receivedQuantity.compareTo(quantity) == 0;
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) throw new BusinessRuleException(field + " is required");
        return value.trim();
    }

    public UUID getId() { return id; }
    public UUID getSourceRequestItemId() { return sourceRequestItemId; }
    public String getDescription() { return description; }
    public BigDecimal getQuantity() { return quantity; }
    public String getUnit() { return unit; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getTotal() { return total; }
    public BigDecimal getReceivedQuantity() { return receivedQuantity; }
}
