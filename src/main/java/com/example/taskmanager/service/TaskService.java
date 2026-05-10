package com.example.taskmanager.service;

import com.example.taskmanager.models.Importance;
import com.example.taskmanager.models.Status;
import com.example.taskmanager.models.Task;
import com.example.taskmanager.models.User;
import com.example.taskmanager.repository.ImportanceRepository;
import com.example.taskmanager.repository.StatusRepository;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.service.somelogic.TaskStatusTransitionRules;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TaskService {
    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private StatusRepository statusRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ImportanceRepository importanceRepository;

    public List<Task> findAllTasks() {
        return taskRepository.findAll();
    }

    public Task createTask(String title, String content, LocalDateTime deadline,
                           Integer importanceId, String authorUsername,
                           Integer executorId, Integer statusId) {

        User author = userRepository.findByUsername(authorUsername);
        if (author == null) {
            throw new EntityNotFoundException("Author not found");
        }

        User executor = userRepository.findById(executorId)
                .orElseThrow(() -> new EntityNotFoundException("Executor not found"));

        Importance importance = importanceRepository.findById(importanceId)
                .orElseThrow(() -> new EntityNotFoundException("Importance not found"));

        Status status = statusRepository.findById(statusId)
                .orElseGet(() -> {
                    // Если статус не найден, используем черновик
                    return statusRepository.findByName("черновик");

                });
        Task task = new Task();
        task.setName(title);
        task.setContent(content);
        task.setDeadline(deadline);
        task.setImportance(importance);
        task.setAuthor(author);
        task.setExecutor(executor);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        task.setStatus(status);
        return taskRepository.save(task);
    }
    public List<Task> findTasksByDeadlineBetween(LocalDateTime start, LocalDateTime end) {
        List<String> allowedStatusNames = List.of("Назначена", "В работе", "На проверке", "Доработка");

        return taskRepository.findByDeadlineBetween(start, end).stream()
                .filter(task -> allowedStatusNames.contains(task.getStatus().getName()))
                .collect(Collectors.toList());
    }
    public List<Task> findTaskByDeadlineAndExecutor(LocalDateTime start, LocalDateTime end, User executor){
        List<String> allowedStatusNames = List.of("Назначена", "В работе", "На проверке", "Доработка");
        return taskRepository.findByDeadlineBetweenAndExecutor(start,end,executor).stream()
                .filter(task -> allowedStatusNames.contains(task.getStatus().getName()))
                .collect(Collectors.toList());
    }

    public void save(Task task){
        taskRepository.save(task);
    }

    public Task findById(Integer id){
        return taskRepository.findById(id).get();
    }

    public void deleteById (int id){
        taskRepository.deleteById(id);
    }


    public Task updateTask(
            Integer taskId,
            String name,
            String content,
            Integer importanceId,
            Integer statusId,
            Integer authorId,
            Integer executorId,
            LocalDateTime deadline) {

        Task existingTask = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Задача не найдена: " + taskId));

        Importance importance = importanceRepository.findById(importanceId)
                .orElseThrow(() -> new EntityNotFoundException("Важность не найдена: " + importanceId));

        Status status = statusRepository.findById(statusId)
                .orElseThrow(() -> new EntityNotFoundException("Статус не найден: " + statusId));

        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new EntityNotFoundException("Автор не найден: " + authorId));

        User executor = userRepository.findById(executorId)
                .orElseThrow(() -> new EntityNotFoundException("Исполнитель не найден: " + executorId));

        existingTask.setName(name);
        existingTask.setContent(content);
        existingTask.setImportance(importance);
        existingTask.setStatus(status);
        existingTask.setAuthor(author);
        existingTask.setExecutor(executor);
        existingTask.setDeadline(deadline);
        return taskRepository.save(existingTask);
    }

    public Map<String, Long> countTasksByStatusName(User author) {
        return taskRepository.findByAuthor(author)
                .stream()
                .filter(task -> task.getStatus() != null)
                .collect(Collectors.groupingBy(
                        task -> task.getStatus().getName(),
                        Collectors.counting()
                ));
    }


    public Map<String, Long> countTasksByStatusNameAnsExcecutor(User user) {
        return taskRepository.findByExecutor(user)
                .stream()
                .filter(task -> task.getStatus() != null)
                .collect(Collectors.groupingBy(
                        task -> task.getStatus().getName(),
                        Collectors.counting()
                ));
    }

    public List<Task> findTasksByExecutor(User executor) {
        List<String> allowedStatusNames = List.of("Назначена", "В работе", "На проверке", "Доработка");
        return taskRepository.findByExecutor(executor).stream()
                .filter(task -> allowedStatusNames.contains(task.getStatus().getName()))
                .collect(Collectors.toList());
    }

    public List<Task> findTasksByAuthor(User author) {
        List<String> allowedStatusNames = List.of("Назначена", "В работе", "На проверке", "Доработка");
        return taskRepository.findByAuthor(author).stream()
                .filter(task -> allowedStatusNames.contains(task.getStatus().getName()))
                .collect(Collectors.toList());
    }
    public List<Task> findTasksByAuthorAndStatus(User author, Status status) {
        return taskRepository.findByAuthorAndStatusOrderByIdDesc(author, status);
    }

    public List<Task> findTasksByExecutorAndStatus(User executor, Status status){
        return taskRepository.findByExecutorAndStatusOrderByIdDesc(executor, status);
    }
}




