package com.cloudprocure.order.client;

import com.cloudprocure.order.client.dto.ActiveSupplier;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "supplier-service")
public interface SupplierClient {
    @GetMapping("/internal/suppliers/{id}/active")
    ActiveSupplier getActive(@PathVariable UUID id);
}
