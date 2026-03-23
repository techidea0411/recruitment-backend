package com.company.recruitment.util;

import com.company.recruitment.exception.FileStorageException;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Component
public class FileStorageUtil {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageUtil.class);

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Value("${app.upload.allowed-types}")
    private String allowedTypes;

    @Value("${app.upload.max-size}")
    private long maxSize;

    private Path uploadPath;
    private List<String> allowedTypesList;

    @PostConstruct
    public void init() {
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.allowedTypesList = Arrays.asList(allowedTypes.split(","));
        try {
            Files.createDirectories(uploadPath);
            logger.info("Upload directory initialized at: {}", uploadPath);
        } catch (IOException ex) {
            throw new FileStorageException("Could not create upload directory: " + uploadPath, ex);
        }
    }

    public String storeFile(MultipartFile file, String subDir) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("Cannot store empty file");
        }

        String contentType = file.getContentType();
        if (contentType == null || !allowedTypesList.contains(contentType.trim())) {
            throw new FileStorageException(
                    "File type '" + contentType + "' is not allowed. Allowed types: " + allowedTypes);
        }

        if (file.getSize() > maxSize) {
            throw new FileStorageException(
                    "File size " + file.getSize() + " bytes exceeds maximum allowed size of " + maxSize + " bytes");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String uniqueFilename = UUID.randomUUID() + extension;

        try {
            Path targetDir = uploadPath.resolve(subDir).normalize();
            if (!targetDir.startsWith(uploadPath)) {
                throw new FileStorageException("Cannot store file outside of upload directory");
            }
            Files.createDirectories(targetDir);

            Path targetPath = targetDir.resolve(uniqueFilename).normalize();
            if (!targetPath.startsWith(targetDir)) {
                throw new FileStorageException("Cannot store file outside of target directory");
            }

            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            logger.info("File stored successfully: {}", targetPath);

            return Paths.get(subDir, uniqueFilename).toString();
        } catch (IOException ex) {
            throw new FileStorageException("Failed to store file " + uniqueFilename, ex);
        }
    }

    public void deleteFile(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            logger.warn("Attempted to delete file with null or blank path");
            return;
        }

        try {
            Path targetPath = uploadPath.resolve(filePath).normalize();
            if (!targetPath.startsWith(uploadPath)) {
                throw new FileStorageException("Cannot delete file outside of upload directory");
            }

            if (Files.exists(targetPath)) {
                Files.delete(targetPath);
                logger.info("File deleted successfully: {}", targetPath);
            } else {
                logger.warn("File not found for deletion: {}", targetPath);
            }
        } catch (IOException ex) {
            throw new FileStorageException("Failed to delete file: " + filePath, ex);
        }
    }
}
