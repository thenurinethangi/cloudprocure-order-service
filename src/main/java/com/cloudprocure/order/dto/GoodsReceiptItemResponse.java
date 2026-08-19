package com.cloudprocure.order.dto;

import com.cloudprocure.order.domain.GoodsReceiptItem;

import java.math.BigDecimal;
import java.util.UUID;

public record GoodsReceiptItemResponse(UUID id, UUID purchaseOrderItemId, BigDecimal quantityReceived, String notes) {
    static GoodsReceiptItemResponse from(GoodsReceiptItem item) {
        return new GoodsReceiptItemResponse(item.getId(), item.getPurchaseOrderItemId(),
                item.getQuantityReceived(), item.getNotes());
    }
}
