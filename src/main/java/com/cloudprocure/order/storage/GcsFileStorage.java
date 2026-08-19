package com.cloudprocure.order.storage;

import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component @Profile({"prod", "gcp"})
public class GcsFileStorage implements FileStorage {
    private final Storage storage; private final String bucket;
    public GcsFileStorage(@Value("${cloudprocure.storage.project-id}") String project,
                          @Value("${cloudprocure.storage.bucket}") String bucket) {
        this.storage = StorageOptions.newBuilder().setProjectId(project).build().getService(); this.bucket = bucket;
    }
    @Override public void store(String name, byte[] content, String type) {
        storage.create(BlobInfo.newBuilder(BlobId.of(bucket, name)).setContentType(type).build(), content);
    }
    @Override public byte[] load(String name) { return storage.readAllBytes(bucket, name); }
}
