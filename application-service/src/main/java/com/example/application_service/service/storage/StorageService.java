package com.example.application_service.service.storage;

import com.example.application_service.enums.PhotoType;
import com.example.application_service.enums.StorageType;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

public interface StorageService {
    StorageType getStorageType();

    String saveFile(MultipartFile file, PhotoType folder);

    InputStream getFile(String objectKey);

    void deleteFile(String objectKey);
}
