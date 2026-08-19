package com.cloudprocure.order.domain;

import com.cloudprocure.order.exception.BusinessRuleException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "invoice_records")
public class InvoiceRecord {
    @Id private UUID id;
    @Column(name = "purchase_order_id", nullable = false) private UUID purchaseOrderId;
    @Column(name = "invoice_number", nullable = false, length = 100) private String invoiceNumber;
    @Column(name = "invoice_date", nullable = false) private LocalDate invoiceDate;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(nullable = false, length = 3) private String currency;
    @Column(name = "storage_object_name", length = 700) private String storageObjectName;
    @Column(name = "original_file_name", length = 255) private String originalFileName;
    @Column(name = "content_type", length = 150) private String contentType;
    @Column(name = "size_bytes") private Long sizeBytes;
    @Column(name = "uploaded_by", nullable = false, length = 254) private String uploadedBy;
    @Column(name = "created_at", nullable = false) private Instant createdAt;

    protected InvoiceRecord() {}

    public static InvoiceRecord create(UUID id, UUID orderId, String invoiceNumber, LocalDate invoiceDate,
                                       BigDecimal amount, String currency, String uploadedBy, Instant now) {
        if (amount == null || amount.signum() < 0) throw new BusinessRuleException("Invoice amount cannot be negative");
        InvoiceRecord invoice = new InvoiceRecord();
        invoice.id = id;
        invoice.purchaseOrderId = orderId;
        invoice.invoiceNumber = required(invoiceNumber, "Invoice number");
        invoice.invoiceDate = invoiceDate;
        invoice.amount = amount.setScale(2, RoundingMode.HALF_UP);
        invoice.currency = required(currency, "Currency").toUpperCase();
        invoice.uploadedBy = required(uploadedBy, "Uploaded by");
        invoice.createdAt = now;
        return invoice;
    }

    public void attachDocument(String objectName, String originalFileName, String contentType, long sizeBytes) {
        this.storageObjectName = objectName;
        this.originalFileName = originalFileName;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) throw new BusinessRuleException(field + " is required");
        return value.trim();
    }
    public UUID getId() { return id; }
    public UUID getPurchaseOrderId() { return purchaseOrderId; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public LocalDate getInvoiceDate() { return invoiceDate; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getStorageObjectName() { return storageObjectName; }
    public String getOriginalFileName() { return originalFileName; }
    public String getContentType() { return contentType; }
    public Long getSizeBytes() { return sizeBytes; }
    public String getUploadedBy() { return uploadedBy; }
    public Instant getCreatedAt() { return createdAt; }
}
