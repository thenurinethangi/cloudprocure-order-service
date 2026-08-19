package com.cloudprocure.order.storage;

public interface FileStorage {
    void store(String objectName, byte[] content, String contentType);
    byte[] load(String objectName);
}
