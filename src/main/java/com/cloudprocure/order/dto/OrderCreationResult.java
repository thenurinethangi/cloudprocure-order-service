package com.cloudprocure.order.dto;

public record OrderCreationResult(OrderResponse order, boolean created) {
}
