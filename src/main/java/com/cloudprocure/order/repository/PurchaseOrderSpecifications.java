package com.cloudprocure.order.repository;

import com.cloudprocure.order.domain.PurchaseOrder;
import com.cloudprocure.order.domain.PurchaseOrderStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.UUID;

public final class PurchaseOrderSpecifications {
    private PurchaseOrderSpecifications() {}

    public static Specification<PurchaseOrder> status(PurchaseOrderStatus status) {
        return status == null ? Specification.unrestricted()
                : (root, query, cb) -> cb.equal(root.get("status"), status);
    }
    public static Specification<PurchaseOrder> supplier(UUID id) {
        return id == null ? Specification.unrestricted()
                : (root, query, cb) -> cb.equal(root.get("supplierId"), id);
    }
    public static Specification<PurchaseOrder> request(UUID id) {
        return id == null ? Specification.unrestricted()
                : (root, query, cb) -> cb.equal(root.get("purchaseRequestId"), id);
    }
    public static Specification<PurchaseOrder> poNumber(String value) {
        return value == null || value.isBlank() ? Specification.unrestricted()
                : (root, query, cb) -> cb.like(cb.lower(root.get("poNumber")), "%" + value.toLowerCase() + "%");
    }
    public static Specification<PurchaseOrder> createdFrom(Instant value) {
        return value == null ? Specification.unrestricted()
                : (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), value);
    }
    public static Specification<PurchaseOrder> createdTo(Instant value) {
        return value == null ? Specification.unrestricted()
                : (root, query, cb) -> cb.lessThanOrEqualTo(root.get("createdAt"), value);
    }
}
