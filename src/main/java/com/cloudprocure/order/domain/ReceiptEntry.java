package com.cloudprocure.order.domain;

import java.math.BigDecimal;
import java.util.UUID;

public record ReceiptEntry(UUID purchaseOrderItemId, BigDecimal quantityReceived, String notes) {
}
