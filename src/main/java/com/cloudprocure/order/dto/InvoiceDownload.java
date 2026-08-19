package com.cloudprocure.order.dto;

public record InvoiceDownload(String filename, String contentType, byte[] content) {
}
