package com.cloudprocure.order.controller;

import com.cloudprocure.order.dto.CreateInvoiceRequest;
import com.cloudprocure.order.dto.InvoiceResponse;
import com.cloudprocure.order.dto.InvoiceDownload;
import com.cloudprocure.order.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders/{orderId}/invoices")
public class InvoiceController {
    private final InvoiceService invoiceService;
    public InvoiceController(InvoiceService invoiceService) { this.invoiceService = invoiceService; }

    @PostMapping
    public ResponseEntity<InvoiceResponse> create(@PathVariable UUID orderId,
                                                  @Valid @RequestBody CreateInvoiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(invoiceService.create(orderId, request));
    }

    @GetMapping
    public List<InvoiceResponse> list(@PathVariable UUID orderId) { return invoiceService.list(orderId); }

    @PostMapping(path = "/{invoiceId}/document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public InvoiceResponse upload(@PathVariable UUID orderId, @PathVariable UUID invoiceId,
                                  @RequestPart("file") MultipartFile file) {
        return invoiceService.upload(orderId, invoiceId, file);
    }

    @GetMapping("/{invoiceId}/download")
    public ResponseEntity<byte[]> download(@PathVariable UUID orderId, @PathVariable UUID invoiceId) {
        InvoiceDownload download = invoiceService.download(orderId, invoiceId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(download.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(download.filename()).build().toString())
                .body(download.content());
    }
}
