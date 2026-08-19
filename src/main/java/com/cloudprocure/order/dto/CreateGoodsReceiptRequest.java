package com.cloudprocure.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public record CreateGoodsReceiptRequest(@PastOrPresent Instant receivedAt, @Size(max = 1000) String notes,
                                        @NotEmpty List<@Valid ReceiptItemRequest> items) {
}
