package com.example.taskmanager.service;


import com.example.taskmanager.models.FileAttachment;
import com.example.taskmanager.models.Message;
import com.example.taskmanager.repository.FileAttachmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileAttachmentService {
    @Autowired
    private FileAttachmentRepository fileAttachmentRepository;

    @Value("${app.upload-dir}")
    private String uploadDir;

    public FileAttachment uploadFile(MultipartFile file, Message message) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("Файл пустой");
        }
        String storedName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
        Path filePath = Paths.get(uploadDir).resolve(storedName).normalize();
        Files.createDirectories(filePath.getParent());
        Files.write(filePath, file.getBytes());
        // Создаём сущность в БД
        FileAttachment attachment = new FileAttachment();
        attachment.setOriginalName(file.getOriginalFilename());
        attachment.setStoredName(storedName);
        attachment.setContentType(file.getContentType());
        attachment.setSize(file.getSize());
        attachment.setMessage(message);

        return fileAttachmentRepository.save(attachment);
    }

}


