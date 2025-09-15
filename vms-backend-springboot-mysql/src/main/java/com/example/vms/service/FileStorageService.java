package com.example.vms.service;

import org.springframework.web.multipart.MultipartFile;
public interface FileStorageService {
    String saveVisitorPhoto(MultipartFile file);
}
