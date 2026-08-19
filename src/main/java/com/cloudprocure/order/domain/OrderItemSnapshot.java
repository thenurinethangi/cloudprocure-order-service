package com.cloudprocure.order.domain;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemSnapshot(UUID sourceRequestItemId, String description, BigDecimal quantity,
                                String unit, BigDecimal unitPrice) {
}
