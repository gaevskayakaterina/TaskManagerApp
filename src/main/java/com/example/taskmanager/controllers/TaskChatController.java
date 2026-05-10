package com.example.taskmanager.controllers;


import com.example.taskmanager.models.Message;
import com.example.taskmanager.models.Task;
import com.example.taskmanager.models.User;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/chat_task")
public class TaskChatController {
    @Autowired
    private MessageService messageService;
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/{id}")
    public String showTaskChat(@PathVariable Integer id, Model model) {
        // Получить задачу
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        // Получить текущего пользователя
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }

        String currentUsername = authentication.getName();
        User currentUser = userRepository.findByUsername(currentUsername);

        // Отмечаем все сообщения как прочитанные при открытии чата
        messageService.markMessagesAsRead(task.getId(), currentUser.getId());

        // Получить сообщения для этой задачи
        List<Message> messages = messageService.getMessagesByTask(id);


        // Добавить данные в модель
        model.addAttribute("task", task);
        model.addAttribute("messages", messages);
        model.addAttribute("currentUserId", currentUser.getId());
        model.addAttribute("currentUsername", currentUser.getUsername());

        return "chat_task";
    }




    @PostMapping("/{taskId}/messages")
    public String createMessage(
            @PathVariable Integer taskId,
            @RequestParam String content,
            @RequestParam Integer authorId) {

        Message createdMessage = messageService.createMessage(content, authorId, taskId);

        return "redirect:/chat_task/" + taskId;
    }


    @PostMapping("/{taskId}/messages/upload")
    public String uploadFile(
            @PathVariable Integer taskId,
            @RequestParam("file") MultipartFile file,
            @RequestParam Integer authorId) throws IOException {

        // Проверяем, что файл не пустой (даже если "required", лучше перестраховаться)
        if (file.isEmpty()) {
            throw new IOException("Файл не был выбран или пуст");
        }

        // Вызываем сервис, который сохранит файл и создаст сообщение
        messageService.createMessageWithFile("", authorId, taskId, file);

        // Перенаправляем обратно в чат
        return "redirect:/chat_task/" + taskId;
    }
}