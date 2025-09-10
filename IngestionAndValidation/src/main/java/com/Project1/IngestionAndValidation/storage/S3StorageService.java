//package com.Project1.IngestionAndValidation.services;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//import software.amazon.awssdk.core.sync.RequestBody;
//import software.amazon.awssdk.services.s3.S3Client;
//import software.amazon.awssdk.services.s3.model.PutObjectRequest;
//
//import java.nio.file.Path;
//
//@Service
//public class S3Service {
//
//    private final S3Client s3;
//
//    @Value("${aws.s3.bucket-name}")
//    private String bucketName;
//
//
//    public S3Service(S3Client s3) {
//        this.s3 = s3;
//    }
//
//    // This method is for uploading local files. It's good for a controller, but we won't use it in the ingestion flow.
//    public void uploadFile(Path filePath, String key) {
//        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
//                .bucket(bucketName)
//                .key(key)
//                .build();
//        s3.putObject(putObjectRequest, filePath);
//    }
//
//    // 🚀 New method to upload a string payload directly, which is what we need for the ingestion flow.
//    public void uploadPayload(String key, String payload) {
//        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
//                .bucket(bucketName)
//                .key(key)
//                .build();
//        s3.putObject(putObjectRequest, RequestBody.fromString(payload));
//        System.out.println("✅ Uploaded to S3: " + key);
//    }
//}
//
package com.Project1.IngestionAndValidation.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class S3StorageService implements StorageService {
    private final S3Client s3Client;
    private final String bucketName;

    public S3StorageService(S3Client s3Client, @Value("${aws.s3.bucket-name}") String bucketName) {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
    }

    @Override
    public String store(String key, String content) {
        try {
            String s3Key = "ingestion/" + key + ".json";
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(s3Key)
                    .build();

            s3Client.putObject(request, RequestBody.fromString(content));
            return s3Key;
        } catch (Exception e) {
            throw new RuntimeException("Failed to store in S3", e);
        }
    }

    @Override
    public String retrieve(String key) {
        // Implementation for retrieval
        return null;
    }

    @Override
    public void delete(String key) {
        // Implementation for deletion
    }
}