package com.example.vms.service.impl;

import com.example.vms.service.FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {
    private static final Logger log = LoggerFactory.getLogger(FileStorageServiceImpl.class);
    private final Path uploadDir;

    public FileStorageServiceImpl(@Value("${app.upload.dir:uploads}") String dir) {
        this.uploadDir = Paths.get(dir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    @Override
    public String saveVisitorPhoto(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        try {
            String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
            String filename = UUID.randomUUID() + (ext != null ? "." + ext : "");
            Path target = uploadDir.resolve(filename);

            file.transferTo(target.toFile());
            String rel = "/" + uploadDir.getFileName() + "/" + filename;
            log.info("Saved photo at {}", target);

            return rel;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
