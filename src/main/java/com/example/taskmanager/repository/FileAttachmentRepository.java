package com.example.taskmanager.repository;

import com.example.taskmanager.models.FileAttachment;
import com.example.taskmanager.models.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileAttachmentRepository extends JpaRepository<FileAttachment, Integer> {
    FileAttachment findByStoredName(String storedName);
}