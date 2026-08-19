package com.cloudprocure.order.client.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ApprovedPurchaseRequestItem(UUID id, String description, BigDecimal quantity, String unit,
                                          BigDecimal estimatedUnitPrice) {
}
