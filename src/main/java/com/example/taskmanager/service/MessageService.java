package com.example.taskmanager.service;


import com.example.taskmanager.models.Message;
import com.example.taskmanager.models.Task;
import com.example.taskmanager.models.User;
import com.example.taskmanager.repository.MessageRepository;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class MessageService {
    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FileAttachmentService fileAttachmentService;

    @Value("${app.upload-dir}")
    private String uploadDir;

    public Message createMessage(String content, Integer authorId, Integer taskId) {

        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        Message message = new Message();
        message.setContent(content);
        message.setAuthor(author);
        message.setTask(task);
        message.setRead(false);

        return messageRepository.save(message);
    }



    public List<Message> getMessagesByTask(Integer taskId) {
        return messageRepository.findMessagesByTaskIdWithFileAttachments(taskId);
    }


    public Message createMessageWithFile(String content, Integer authorId, Integer taskId, MultipartFile file) throws IOException {
        Message message = createMessage(content, authorId, taskId); // создаём сообщение

        if (file != null && !file.isEmpty()) {
            fileAttachmentService.uploadFile(file, message); // прикрепляем файл
        }

        return message;
    }

    public Integer countUnreadMessagesByTaskAndUser(Integer taskId, Integer userId) {
        return messageRepository.countUnreadMessagesByTaskAndUser(taskId, userId);
    }

    public void markMessagesAsRead(Integer taskId, Integer userId) {
        List<Message> unreadMessages = messageRepository.findByTaskIdAndAuthorIdNotAndIsReadFalse(
                taskId, userId
        );

        for (Message message : unreadMessages) {
            message.setRead(true);
        }
        messageRepository.saveAll(unreadMessages);
    }
}
