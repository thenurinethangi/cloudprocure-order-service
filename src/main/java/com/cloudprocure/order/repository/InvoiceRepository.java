package com.cloudprocure.order.repository;

import com.cloudprocure.order.domain.InvoiceRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<InvoiceRecord, UUID> {
    List<InvoiceRecord> findAllByPurchaseOrderIdOrderByCreatedAtDesc(UUID orderId);
    Optional<InvoiceRecord> findByIdAndPurchaseOrderId(UUID id, UUID orderId);
}
