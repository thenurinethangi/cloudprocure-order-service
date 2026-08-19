package com.cloudprocure.order.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "goods_receipts")
public class GoodsReceipt {
    @Id private UUID id;
    @Column(name = "receipt_number", nullable = false, unique = true, length = 40) private String receiptNumber;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_order_id", nullable = false) private PurchaseOrder purchaseOrder;
    @Column(name = "received_by", nullable = false, length = 254) private String receivedBy;
    @Column(name = "received_at", nullable = false) private Instant receivedAt;
    @Column(length = 1000) private String notes;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private GoodsReceiptStatus status;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @OneToMany(mappedBy = "goodsReceipt", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC") private final List<GoodsReceiptItem> items = new ArrayList<>();

    protected GoodsReceipt() {
    }

    static GoodsReceipt create(UUID id, String receiptNumber, PurchaseOrder order, String receivedBy,
                               Instant receivedAt, String notes, List<ReceiptEntry> entries) {
        GoodsReceipt receipt = new GoodsReceipt();
        receipt.id = id;
        receipt.receiptNumber = receiptNumber;
        receipt.purchaseOrder = order;
        receipt.receivedBy = receivedBy;
        receipt.receivedAt = receivedAt;
        receipt.notes = notes == null || notes.isBlank() ? null : notes.trim();
        receipt.status = GoodsReceiptStatus.RECORDED;
        receipt.createdAt = receivedAt;
        for (ReceiptEntry entry : entries) {
            receipt.items.add(GoodsReceiptItem.create(UUID.randomUUID(), receipt, entry));
        }
        return receipt;
    }

    public UUID getId() { return id; }
    public String getReceiptNumber() { return receiptNumber; }
    public String getReceivedBy() { return receivedBy; }
    public Instant getReceivedAt() { return receivedAt; }
    public String getNotes() { return notes; }
    public GoodsReceiptStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public List<GoodsReceiptItem> getItems() { return List.copyOf(items); }
}
