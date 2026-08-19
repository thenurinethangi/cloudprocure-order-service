package com.cloudprocure.order.dto;

import com.cloudprocure.order.domain.PurchaseOrderItem;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(UUID id, UUID sourceRequestItemId, String description, BigDecimal quantity,
                                String unit, BigDecimal unitPrice, BigDecimal total, BigDecimal receivedQuantity) {
    static OrderItemResponse from(PurchaseOrderItem item) {
        return new OrderItemResponse(item.getId(), item.getSourceRequestItemId(), item.getDescription(),
                item.getQuantity(), item.getUnit(), item.getUnitPrice(), item.getTotal(), item.getReceivedQuantity());
    }
}
