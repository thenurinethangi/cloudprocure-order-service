package com.cloudprocure.order.client.dto;

import java.util.UUID;

public record ActiveSupplier(UUID id, String code, String name, String status) {
}
