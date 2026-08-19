package com.cloudprocure.order.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record CreateOrderRequest(@NotNull UUID purchaseRequestId, @NotNull UUID supplierId,
                                 @NotNull @FutureOrPresent LocalDate expectedDeliveryDate) {
}
