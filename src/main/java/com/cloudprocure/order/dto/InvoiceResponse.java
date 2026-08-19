package com.cloudprocure.order.dto;

import com.cloudprocure.order.domain.InvoiceRecord;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record InvoiceResponse(UUID id, UUID purchaseOrderId, String invoiceNumber, LocalDate invoiceDate,
                              BigDecimal amount, String currency, String originalFileName, String contentType,
                              Long sizeBytes, String uploadedBy, Instant createdAt) {
    public static InvoiceResponse from(InvoiceRecord invoice) {
        return new InvoiceResponse(invoice.getId(), invoice.getPurchaseOrderId(), invoice.getInvoiceNumber(),
                invoice.getInvoiceDate(), invoice.getAmount(), invoice.getCurrency(), invoice.getOriginalFileName(),
                invoice.getContentType(), invoice.getSizeBytes(), invoice.getUploadedBy(), invoice.getCreatedAt());
    }
}
