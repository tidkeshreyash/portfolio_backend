package com.adminPanel.portfolio.service;


import com.adminPanel.portfolio.exception.BadRequestException;
import com.adminPanel.portfolio.exception.FileStorageException;
import com.adminPanel.portfolio.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${app.file.upload-dir}")
    private String uploadDir;

    public String storeResume(MultipartFile file) {

        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        if (!MediaType.APPLICATION_PDF_VALUE.equals(file.getContentType())) {
            throw new BadRequestException("Only PDF files are allowed");
        }

        try {
            Path uploadPath = Paths.get(uploadDir);
            Files.createDirectories(uploadPath);

            String fileName = UUID.randomUUID()
                    + "_" + file.getOriginalFilename();

            Path filePath = uploadPath.resolve(fileName);

            file.transferTo(filePath);

            return fileName;

        } catch (IOException e) {
            throw new FileStorageException("Failed to store file");
        }
    }


    public Resource loadResume(String fileName) {

        if (fileName == null || fileName.isBlank()) {
            throw new ResourceNotFoundException("Resume not uploaded");
        }

        try {
            Path filePath = Paths.get(uploadDir).resolve(fileName).normalize();

            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("File not found");
            }

            return resource;

        } catch (MalformedURLException e) {
            throw new FileStorageException("File not found");
        }
    }

}
