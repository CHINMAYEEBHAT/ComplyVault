package com.Project1.IngestionAndValidation.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class S3StorageService implements StorageService {

    private final S3Client s3Client;
    private final String bucketName;

    public S3StorageService(S3Client s3Client, @Value("${aws.s3.bucket-name}") String bucketName) {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
    }

    /**
     * Store content into S3 under a structured folder.
     *
     * @param key       unique stableId for the message
     * @param content   raw JSON payload
     * @param root      top-level folder (e.g. "ingestion")
     * @param subFolder subfolder (e.g. "email", "slack", "validated")
     * @return full S3 key path
     */
    public String store(String key, String content, String root, String subFolder) {
        try {
            // Add timestamped folder for better organization
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd/HH-mm-ss"));
            String s3Key = String.format("%s/%s/%s/%s.json", root, subFolder, timestamp, key);

            log.info("📤 Uploading to S3 → bucket={}, key={}", bucketName, s3Key);

            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(s3Key)
                    .build();

            s3Client.putObject(request, RequestBody.fromString(content));

            log.info("✅ Successfully uploaded to S3: {}/{}", bucketName, s3Key);
            return s3Key;
        } catch (Exception e) {
            log.error("❌ Failed to store in S3 for key={}, error={}", key, e.getMessage(), e);
            throw new RuntimeException("Failed to store in S3", e);
        }
    }

    @Override
    public String store(String key, String content) {
        // Default → ingestion/misc
        return store(key, content, "ingestion", "misc");
    }

    @Override
    public String retrieve(String key) {
        log.warn("⚠️ retrieve() not implemented yet for key={}", key);
        return null;
    }

    @Override
    public void delete(String key) {
        log.warn("⚠️ delete() not implemented yet for key={}", key);
    }
}
