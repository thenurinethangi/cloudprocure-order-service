package com.cloudprocure.order.storage;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component @Profile("test")
public class InMemoryFileStorage implements FileStorage {
    private final Map<String, byte[]> files = new ConcurrentHashMap<>();
    @Override public void store(String name, byte[] content, String type) { files.put(name, content.clone()); }
    @Override public byte[] load(String name) { return files.get(name).clone(); }
}
