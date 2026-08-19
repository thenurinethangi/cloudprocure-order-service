package com.cloudprocure.order.service;

import com.cloudprocure.order.domain.ProcurementSyncStatus;
import com.cloudprocure.order.repository.PurchaseOrderRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ProcurementReconciliationJob {
    private final PurchaseOrderRepository repository;
    private final OrderApplicationService orderService;

    public ProcurementReconciliationJob(PurchaseOrderRepository repository, OrderApplicationService orderService) {
        this.repository = repository;
        this.orderService = orderService;
    }

    @Scheduled(fixedDelayString = "${cloudprocure.reconciliation.fixed-delay:30000}")
    @Transactional
    public void retryPending() {
        repository.findTop100ByProcurementSyncStatusOrderByUpdatedAtAsc(ProcurementSyncStatus.PENDING)
                .forEach(orderService::retrySynchronization);
    }
}
