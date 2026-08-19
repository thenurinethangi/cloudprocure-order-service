package com.cloudprocure.order.controller;

import com.cloudprocure.order.domain.PurchaseOrderStatus;
import com.cloudprocure.order.dto.CancelOrderRequest;
import com.cloudprocure.order.dto.CreateGoodsReceiptRequest;
import com.cloudprocure.order.dto.CreateOrderRequest;
import com.cloudprocure.order.dto.GoodsReceiptResponse;
import com.cloudprocure.order.dto.OrderCreationResult;
import com.cloudprocure.order.dto.OrderResponse;
import com.cloudprocure.order.dto.PageResponse;
import com.cloudprocure.order.service.OrderApplicationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderApplicationService orderService;

    public OrderController(OrderApplicationService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        OrderCreationResult result = orderService.create(request);
        if (result.created()) {
            ResponseEntity.BodyBuilder response = ResponseEntity.status(HttpStatus.CREATED);
            if (result.order() != null) response.location(URI.create("/api/orders/" + result.order().id()));
            return response.body(result.order());
        }
        return ResponseEntity.ok(result.order());
    }

    @GetMapping
    public PageResponse<OrderResponse> list(@RequestParam(required = false) PurchaseOrderStatus status,
                                            @RequestParam(required = false) UUID supplierId,
                                            @RequestParam(required = false) UUID purchaseRequestId,
                                            @RequestParam(required = false) String poNumber,
                                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdFrom,
                                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdTo,
                                            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
                                            Pageable pageable) {
        return orderService.list(status, supplierId, purchaseRequestId, poNumber, createdFrom, createdTo, pageable);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable UUID id) { return orderService.get(id); }

    @PostMapping("/{id}/issue")
    public OrderResponse issue(@PathVariable UUID id) { return orderService.issue(id); }

    @PostMapping("/{id}/acknowledge")
    public OrderResponse acknowledge(@PathVariable UUID id) { return orderService.acknowledge(id); }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable UUID id, @Valid @RequestBody CancelOrderRequest request) {
        return orderService.cancel(id, request.reason());
    }

    @PostMapping("/{id}/goods-receipts")
    public ResponseEntity<GoodsReceiptResponse> receipt(@PathVariable UUID id,
                                                        @Valid @RequestBody CreateGoodsReceiptRequest request) {
        GoodsReceiptResponse receipt = orderService.recordReceipt(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(receipt);
    }

    @GetMapping("/{id}/goods-receipts")
    public List<GoodsReceiptResponse> receipts(@PathVariable UUID id) { return orderService.receipts(id); }

    @PostMapping("/{id}/close")
    public OrderResponse close(@PathVariable UUID id) { return orderService.close(id); }
}
