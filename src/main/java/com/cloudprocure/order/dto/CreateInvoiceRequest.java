package com.cloudprocure.order.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateInvoiceRequest(@NotBlank @Size(max = 100) String invoiceNumber,
                                   @NotNull @PastOrPresent LocalDate invoiceDate,
                                   @NotNull @DecimalMin("0.00") @Digits(integer = 17, fraction = 2) BigDecimal amount,
                                   @NotBlank @Pattern(regexp = "[A-Za-z]{3}") String currency) {
}
