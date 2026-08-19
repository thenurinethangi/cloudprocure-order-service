package com.cloudprocure.order.dto;

import com.cloudprocure.order.domain.GoodsReceipt;
import com.cloudprocure.order.domain.GoodsReceiptStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record GoodsReceiptResponse(UUID id, String receiptNumber, String receivedBy, Instant receivedAt,
                                   String notes, GoodsReceiptStatus status, List<GoodsReceiptItemResponse> items) {
    public static GoodsReceiptResponse from(GoodsReceipt receipt) {
        return new GoodsReceiptResponse(receipt.getId(), receipt.getReceiptNumber(), receipt.getReceivedBy(),
                receipt.getReceivedAt(), receipt.getNotes(), receipt.getStatus(),
                receipt.getItems().stream().map(GoodsReceiptItemResponse::from).toList());
    }
}
