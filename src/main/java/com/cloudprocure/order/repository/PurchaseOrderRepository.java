package com.cloudprocure.order.repository;

import com.cloudprocure.order.domain.ProcurementSyncStatus;
import com.cloudprocure.order.domain.PurchaseOrder;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, UUID>,
        JpaSpecificationExecutor<PurchaseOrder> {
    @EntityGraph(attributePaths = "items")
    Optional<PurchaseOrder> findByPurchaseRequestId(UUID purchaseRequestId);

    @EntityGraph(attributePaths = "items")
    @Query("select purchaseOrder from PurchaseOrder purchaseOrder where purchaseOrder.id = :id")
    Optional<PurchaseOrder> findDetailedById(@Param("id") UUID id);

    List<PurchaseOrder> findTop100ByProcurementSyncStatusOrderByUpdatedAtAsc(ProcurementSyncStatus status);
}
