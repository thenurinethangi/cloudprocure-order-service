package com.cloudprocure.order.client;

import com.cloudprocure.order.client.dto.ApprovedPurchaseRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.UUID;

@FeignClient(name = "procurement-service")
public interface ProcurementClient {
    @GetMapping("/internal/procurement/requests/{id}/approved")
    ApprovedPurchaseRequest getApproved(@PathVariable UUID id);

    @PutMapping("/internal/procurement/requests/{id}/ordered")
    void markOrdered(@PathVariable UUID id);

    @PutMapping("/internal/procurement/requests/{id}/completed")
    void markCompleted(@PathVariable UUID id);
}
