package com.cloudprocure.order.client.dto;

import java.util.List;
import java.util.UUID;

public record ApprovedPurchaseRequest(UUID id, String status, UUID selectedSupplierId, String currency,
                                      List<ApprovedPurchaseRequestItem> items) {
}
