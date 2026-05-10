package com.example.taskmanager.controllers;


import com.example.taskmanager.models.FileAttachment;
import com.example.taskmanager.repository.FileAttachmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
public class FileController {
    @Autowired
    private FileAttachmentRepository fileAttachmentRepository;
    @Value("${app.upload-dir}")
    private String uploadDir;
    @GetMapping("/chat_task/file/{storedName}")
    public ResponseEntity<UrlResource> downloadFile(@PathVariable String storedName) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(storedName).normalize();
            UrlResource resource = new UrlResource(filePath.toUri());
            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }
            FileAttachment filename = fileAttachmentRepository.findByStoredName(storedName);
            String originalName = filename.getOriginalName();
            ContentDisposition contentDisposition = ContentDisposition
                    .builder("attachment")
                    .filename(originalName, StandardCharsets.UTF_8)
                    .build();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                    .body(resource);
        } catch (MalformedURLException e) {
            return ResponseEntity.status(500).build();
        }
    }
}


