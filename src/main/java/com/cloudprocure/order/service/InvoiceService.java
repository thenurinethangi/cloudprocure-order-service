package com.cloudprocure.order.service;

import com.cloudprocure.order.activity.ActivityEvent;
import com.cloudprocure.order.activity.ActivityPublisher;
import com.cloudprocure.order.domain.InvoiceRecord;
import com.cloudprocure.order.dto.CreateInvoiceRequest;
import com.cloudprocure.order.dto.InvoiceResponse;
import com.cloudprocure.order.dto.InvoiceDownload;
import com.cloudprocure.order.exception.ResourceNotFoundException;
import com.cloudprocure.order.repository.InvoiceRepository;
import com.cloudprocure.order.repository.PurchaseOrderRepository;
import com.cloudprocure.order.storage.FileStorage;
import com.cloudprocure.order.storage.FileValidation;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.UUID;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;

@Service
public class InvoiceService {
    private final InvoiceRepository invoices;
    private final PurchaseOrderRepository orders;
    private final ActorProvider actorProvider;
    private final Clock clock;
    private final FileStorage storage;
    private final FileValidation validation;
    private final ActivityPublisher activities;

    public InvoiceService(InvoiceRepository invoices, PurchaseOrderRepository orders,
                          ActorProvider actorProvider, Clock clock, FileStorage storage,
                          FileValidation validation, ActivityPublisher activities) {
        this.invoices = invoices;
        this.orders = orders;
        this.actorProvider = actorProvider;
        this.clock = clock;
        this.storage = storage; this.validation = validation; this.activities = activities;
    }

    @Transactional
    public InvoiceResponse create(UUID orderId, CreateInvoiceRequest request) {
        if (!orders.existsById(orderId)) throw new ResourceNotFoundException("Purchase order not found");
        InvoiceRecord invoice = InvoiceRecord.create(UUID.randomUUID(), orderId, request.invoiceNumber(),
                request.invoiceDate(), request.amount(), request.currency(), actorProvider.currentActorEmail(),
                clock.instant());
        InvoiceRecord saved = invoices.save(invoice);
        publish(saved, "INVOICE_RECORDED", "Invoice metadata recorded");
        return InvoiceResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse> list(UUID orderId) {
        if (!orders.existsById(orderId)) throw new ResourceNotFoundException("Purchase order not found");
        return invoices.findAllByPurchaseOrderIdOrderByCreatedAtDesc(orderId).stream()
                .map(InvoiceResponse::from).toList();
    }

    @Transactional
    public InvoiceResponse upload(UUID orderId, UUID invoiceId, MultipartFile file) {
        InvoiceRecord invoice = find(orderId, invoiceId);
        String sanitized = validation.validate(file);
        String objectName = "orders/%s/invoices/%s-%s".formatted(orderId, UUID.randomUUID(), sanitized);
        try { storage.store(objectName, file.getBytes(), file.getContentType()); }
        catch (java.io.IOException exception) { throw new IllegalStateException("Could not read uploaded file", exception); }
        invoice.attachDocument(objectName, file.getOriginalFilename(), file.getContentType(), file.getSize());
        publish(invoice, "INVOICE_DOCUMENT_UPLOADED", "Invoice document uploaded");
        return InvoiceResponse.from(invoice);
    }

    @Transactional(readOnly = true)
    public InvoiceDownload download(UUID orderId, UUID invoiceId) {
        InvoiceRecord invoice = find(orderId, invoiceId);
        if (invoice.getStorageObjectName() == null) throw new ResourceNotFoundException("Invoice document not found");
        return new InvoiceDownload(invoice.getOriginalFileName(), invoice.getContentType(),
                storage.load(invoice.getStorageObjectName()));
    }

    private InvoiceRecord find(UUID orderId, UUID invoiceId) {
        return invoices.findByIdAndPurchaseOrderId(invoiceId, orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
    }

    private void publish(InvoiceRecord invoice, String type, String summary) {
        activities.publish(new ActivityEvent(UUID.randomUUID(), "order-service", type, "INVOICE",
                invoice.getId().toString(), actorProvider.currentActorEmail(), summary,
                Map.of("orderId", invoice.getPurchaseOrderId().toString(), "invoiceNumber", invoice.getInvoiceNumber()),
                clock.instant()));
    }
}
