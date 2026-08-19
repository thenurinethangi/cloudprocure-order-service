package com.cloudprocure.order.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "goods_receipt_items")
public class GoodsReceiptItem {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "goods_receipt_id", nullable = false) private GoodsReceipt goodsReceipt;
    @Column(name = "purchase_order_item_id", nullable = false) private UUID purchaseOrderItemId;
    @Column(name = "quantity_received", nullable = false, precision = 19, scale = 4)
    private BigDecimal quantityReceived;
    @Column(length = 1000) private String notes;

    protected GoodsReceiptItem() {
    }

    static GoodsReceiptItem create(UUID id, GoodsReceipt receipt, ReceiptEntry entry) {
        GoodsReceiptItem item = new GoodsReceiptItem();
        item.id = id;
        item.goodsReceipt = receipt;
        item.purchaseOrderItemId = entry.purchaseOrderItemId();
        item.quantityReceived = entry.quantityReceived().stripTrailingZeros();
        item.notes = entry.notes() == null || entry.notes().isBlank() ? null : entry.notes().trim();
        return item;
    }

    public UUID getId() { return id; }
    public UUID getPurchaseOrderItemId() { return purchaseOrderItemId; }
    public BigDecimal getQuantityReceived() { return quantityReceived; }
    public String getNotes() { return notes; }
}
