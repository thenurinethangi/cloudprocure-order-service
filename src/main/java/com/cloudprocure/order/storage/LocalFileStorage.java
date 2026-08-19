package com.cloudprocure.order.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

@Component @Profile({"local", "demo"})
public class LocalFileStorage implements FileStorage {
    private final Path root;
    public LocalFileStorage(@Value("${cloudprocure.storage.root:./.local-storage}") Path root) { this.root = root.toAbsolutePath().normalize(); }
    @Override public void store(String objectName, byte[] content, String contentType) {
        Path target = safe(objectName);
        try { Files.createDirectories(target.getParent()); Files.write(target, content, StandardOpenOption.CREATE_NEW); }
        catch (Exception exception) { throw new IllegalStateException("Could not store the local file", exception); }
    }
    @Override public byte[] load(String objectName) {
        try { return Files.readAllBytes(safe(objectName)); }
        catch (Exception exception) { throw new IllegalStateException("Could not read the local file", exception); }
    }
    private Path safe(String name) {
        Path path = root.resolve(name).normalize();
        if (!path.startsWith(root)) throw new IllegalArgumentException("Unsafe storage object name");
        return path;
    }
}
