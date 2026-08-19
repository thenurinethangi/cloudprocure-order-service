package com.cloudprocure.order.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record ReceiptItemRequest(@NotNull UUID purchaseOrderItemId,
                                 @NotNull @DecimalMin("0.0001") @Digits(integer = 15, fraction = 4)
                                 BigDecimal quantityReceived,
                                 @Size(max = 1000) String notes) {
}
