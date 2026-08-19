package com.cloudprocure.order.domain;

import com.cloudprocure.order.exception.BusinessRuleException;
import com.cloudprocure.order.exception.InvalidTransitionException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PurchaseOrderTest {
    private static final Instant NOW = Instant.parse("2026-08-18T05:00:00Z");

    @Test
    void creationCopiesSnapshotsAndCalculatesTotal() {
        PurchaseOrder order = order();

        assertThat(order.getSupplierNameSnapshot()).isEqualTo("TechSource Lanka");
        assertThat(order.getTotalAmount()).isEqualByComparingTo("2400.00");
        assertThat(order.getStatus()).isEqualTo(PurchaseOrderStatus.CREATED);
        assertThat(order.getProcurementSyncStatus()).isEqualTo(ProcurementSyncStatus.PENDING);
    }

    @Test
    void issueAndAcknowledgeFollowLifecycle() {
        PurchaseOrder order = order();

        order.issue("procurement@example.com", NOW.plusSeconds(1));
        order.acknowledge("procurement@example.com", NOW.plusSeconds(2));

        assertThat(order.getStatus()).isEqualTo(PurchaseOrderStatus.ACKNOWLEDGED);
    }

    @Test
    void cannotAcknowledgeBeforeIssue() {
        assertThatThrownBy(() -> order().acknowledge("actor@example.com", NOW))
                .isInstanceOf(InvalidTransitionException.class);
    }

    @Test
    void receiptCannotExceedRemainingQuantity() {
        PurchaseOrder order = acknowledgedOrder();
        UUID itemId = order.getItems().getFirst().getId();

        assertThatThrownBy(() -> order.recordReceipt(UUID.randomUUID(), "GR-2026-000001",
                "receiver@example.com", NOW, null,
                List.of(new ReceiptEntry(itemId, new BigDecimal("3"), null))))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("remaining");
    }

    @Test
    void cumulativeReceiptsMoveOrderToReceivedThenClose() {
        PurchaseOrder order = acknowledgedOrder();
        UUID itemId = order.getItems().getFirst().getId();

        order.recordReceipt(UUID.randomUUID(), "GR-2026-000001", "receiver@example.com", NOW, null,
                List.of(new ReceiptEntry(itemId, BigDecimal.ONE, null)));
        assertThat(order.getStatus()).isEqualTo(PurchaseOrderStatus.PARTIALLY_RECEIVED);

        order.recordReceipt(UUID.randomUUID(), "GR-2026-000002", "receiver@example.com", NOW, null,
                List.of(new ReceiptEntry(itemId, BigDecimal.ONE, null)));
        assertThat(order.getStatus()).isEqualTo(PurchaseOrderStatus.RECEIVED);

        order.markSynchronized();
        order.close("closer@example.com", NOW.plusSeconds(3));
        assertThat(order.getStatus()).isEqualTo(PurchaseOrderStatus.CLOSED);
        assertThat(order.getProcurementSyncStatus()).isEqualTo(ProcurementSyncStatus.PENDING);
    }

    private PurchaseOrder acknowledgedOrder() {
        PurchaseOrder order = order();
        order.issue("procurement@example.com", NOW);
        order.acknowledge("procurement@example.com", NOW);
        return order;
    }

    private PurchaseOrder order() {
        return PurchaseOrder.create(UUID.randomUUID(), "PO-2026-000001", UUID.randomUUID(), UUID.randomUUID(),
                "TechSource Lanka", "TECH-001", "LKR", LocalDate.of(2026, 9, 30),
                "procurement@example.com", List.of(new OrderItemSnapshot(UUID.randomUUID(), "Laptop",
                        new BigDecimal("2"), "EA", new BigDecimal("1200.00"))), NOW);
    }
}
