package com.example.taskmanager.service;

import com.example.taskmanager.models.Status;
import com.example.taskmanager.models.Task;
import com.example.taskmanager.repository.StatusRepository;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StatusService {
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private StatusRepository statusRepository;
    // Логика разрешённых переходов
    private static final Map<Integer, Set<Integer>> ALLOWED_TRANSITIONS = Map.of(
            1, Set.of(1,2),
            2, Set.of(2, 3, 7),
            3, Set.of(3, 4),
            4, Set.of(4, 5, 6),
            5, Set.of(5, 3, 7),
            6, Set.of(6),
            7, Set.of(7)
    );
    public List<Status> findAllowedStatus(Integer taskId) {
        if (taskId == null) {
            return List.of();
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Задача с ID " + taskId + " не найдена"));

        Status currentStatus = task.getStatus();
        if (currentStatus == null) {
            return List.of();
        }

        int currentStatusId = currentStatus.getId();

        // Получаем разрешённые статусы для перехода
        Set<Integer> allowedTargetIds = ALLOWED_TRANSITIONS.getOrDefault(currentStatusId, Set.of());

        // Фильтруем все статусы, оставляя только разрешённые
        return statusRepository.findAll().stream()
                .filter(status -> allowedTargetIds.contains(status.getId()))
                .toList();
    }
}
