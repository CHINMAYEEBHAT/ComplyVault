package com.Project1.IngestionAndValidation.config;


import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Component
public class LogFolderInitializer {

    // Read from application.properties or use default
    @Value("${log.path:./logs}")
    private String logPath;

    @Value("${service.name:ingestion}")
    private String serviceName;

    private static final Logger log = LoggerFactory.getLogger(LogFolderInitializer.class);

    @PostConstruct
    public void init() throws IOException {
        Path logDir = Paths.get(logPath, serviceName);
        if (!Files.exists(logDir)) {
            Files.createDirectories(logDir);
            log.info("Created log directory: {}", logDir.toAbsolutePath());
        }
    }

}
