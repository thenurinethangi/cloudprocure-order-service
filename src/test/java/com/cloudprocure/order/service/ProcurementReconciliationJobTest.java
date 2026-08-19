package com.cloudprocure.order.service;

import com.cloudprocure.order.domain.ProcurementSyncStatus;
import com.cloudprocure.order.domain.PurchaseOrder;
import com.cloudprocure.order.repository.PurchaseOrderRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProcurementReconciliationJobTest {
    @Test
    void retriesEachPendingOrderIdempotently() {
        PurchaseOrderRepository repository = mock(PurchaseOrderRepository.class);
        OrderApplicationService service = mock(OrderApplicationService.class);
        PurchaseOrder first = mock(PurchaseOrder.class);
        PurchaseOrder second = mock(PurchaseOrder.class);
        when(repository.findTop100ByProcurementSyncStatusOrderByUpdatedAtAsc(ProcurementSyncStatus.PENDING))
                .thenReturn(List.of(first, second));

        new ProcurementReconciliationJob(repository, service).retryPending();

        verify(service).retrySynchronization(first);
        verify(service).retrySynchronization(second);
    }
}
