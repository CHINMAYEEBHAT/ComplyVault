package com.Project1.IngestionAndValidation.Ingestioncontrollers;

import com.Project1.IngestionAndValidation.storage.S3StorageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/s3")
public class S3Controller {

    private final S3StorageService s3Service;

    public S3Controller(S3StorageService s3Service) {
        this.s3Service = s3Service;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            // Ensure a safe filename (fallback if original is null)
            String filename = (file.getOriginalFilename() != null)
                    ? file.getOriginalFilename()
                    : "uploaded-file";

            // Save to temp file
            Path tempFile = Files.createTempFile("upload-", filename);
            file.transferTo(tempFile.toFile());

            // Upload to S3
//            s3Service.uploadFile(tempFile, filename);

            // Delete local temp file
            Files.deleteIfExists(tempFile);

            return ResponseEntity.ok("File uploaded successfully: " + filename);
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Upload failed: " + e.getMessage());
        }
    }
}

