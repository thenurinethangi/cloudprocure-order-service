package com.cloudprocure.order.dto;

import com.cloudprocure.order.domain.ProcurementSyncStatus;
import com.cloudprocure.order.domain.PurchaseOrder;
import com.cloudprocure.order.domain.PurchaseOrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record OrderResponse(UUID id, String poNumber, UUID purchaseRequestId, UUID supplierId,
                            String supplierNameSnapshot, String supplierCodeSnapshot, String currency,
                            BigDecimal totalAmount, LocalDate expectedDeliveryDate, PurchaseOrderStatus status,
                            ProcurementSyncStatus procurementSyncStatus, String createdBy, String issuedBy,
                            String acknowledgedBy, String cancelledBy, String closedBy, String cancellationReason,
                            Instant issuedAt, Instant acknowledgedAt, Instant closedAt, Instant createdAt,
                            Instant updatedAt, long version, List<OrderItemResponse> items,
                            List<GoodsReceiptResponse> goodsReceipts) {
    public static OrderResponse from(PurchaseOrder order) {
        return from(order, order.getGoodsReceipts().stream().map(GoodsReceiptResponse::from).toList());
    }

    public static OrderResponse withoutReceipts(PurchaseOrder order) {
        return from(order, List.of());
    }

    private static OrderResponse from(PurchaseOrder order, List<GoodsReceiptResponse> receipts) {
        return new OrderResponse(order.getId(), order.getPoNumber(), order.getPurchaseRequestId(),
                order.getSupplierId(), order.getSupplierNameSnapshot(), order.getSupplierCodeSnapshot(),
                order.getCurrency(), order.getTotalAmount(), order.getExpectedDeliveryDate(), order.getStatus(),
                order.getProcurementSyncStatus(), order.getCreatedBy(), order.getIssuedBy(), order.getAcknowledgedBy(),
                order.getCancelledBy(), order.getClosedBy(), order.getCancellationReason(), order.getIssuedAt(),
                order.getAcknowledgedAt(), order.getClosedAt(), order.getCreatedAt(), order.getUpdatedAt(),
                order.getVersion(), order.getItems().stream().map(OrderItemResponse::from).toList(), receipts);
    }
}
