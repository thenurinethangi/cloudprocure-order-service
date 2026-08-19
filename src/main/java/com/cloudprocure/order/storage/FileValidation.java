package com.cloudprocure.order.storage;

import com.cloudprocure.order.exception.BusinessRuleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.Set;

@Component
public class FileValidation {
    private static final Set<String> ALLOWED = Set.of("application/pdf", "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "text/plain", "text/csv",
            "image/png", "image/jpeg");
    private final long maxBytes;
    public FileValidation(@Value("${cloudprocure.storage.max-file-size-bytes:10485760}") long maxBytes) { this.maxBytes = maxBytes; }
    public String validate(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BusinessRuleException("Uploaded file cannot be empty");
        if (file.getSize() > maxBytes) throw new BusinessRuleException("Uploaded file exceeds the maximum size");
        String name = file.getOriginalFilename();
        if (name == null || name.isBlank() || name.contains("..") || name.contains("/") || name.contains("\\"))
            throw new BusinessRuleException("Uploaded filename is unsafe");
        String type = file.getContentType();
        if (type == null || !ALLOWED.contains(type.toLowerCase())) throw new BusinessRuleException("Uploaded file type is not allowed");
        try {
            byte[] bytes = file.getBytes();
            if (type.equalsIgnoreCase("application/pdf") && !starts(bytes, "%PDF".getBytes(StandardCharsets.US_ASCII)))
                throw new BusinessRuleException("Uploaded file content does not match its MIME type");
            if (type.equalsIgnoreCase("image/png") && !starts(bytes, new byte[]{(byte) 0x89, 'P', 'N', 'G'}))
                throw new BusinessRuleException("Uploaded file content does not match its MIME type");
            if (type.equalsIgnoreCase("image/jpeg") && !(bytes.length >= 3 && bytes[0] == (byte) 0xff && bytes[1] == (byte) 0xd8))
                throw new BusinessRuleException("Uploaded file content does not match its MIME type");
        } catch (java.io.IOException exception) { throw new BusinessRuleException("Uploaded file content could not be read"); }
        String sanitized = name.trim().replaceAll("[^A-Za-z0-9._-]", "_").replaceAll("_+", "_");
        return sanitized.length() > 180 ? sanitized.substring(sanitized.length() - 180) : sanitized;
    }
    private boolean starts(byte[] bytes, byte[] signature) {
        if (bytes.length < signature.length) return false;
        for (int i = 0; i < signature.length; i++) if (bytes[i] != signature[i]) return false;
        return true;
    }
}
