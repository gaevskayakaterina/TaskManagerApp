package com.example.taskmanager.repository;


import com.example.taskmanager.models.Status;
import com.example.taskmanager.models.Task;
import com.example.taskmanager.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


@Repository
public interface TaskRepository extends JpaRepository<Task, Integer> {
    List<Task> findAll();
    List<Task> findByAuthor(User author);
    List<Task> findByExecutor(User executor);
    List<Task> findByAuthorAndStatusOrderByIdDesc(User author, Status status);
    List<Task> findByExecutorAndStatusOrderByIdDesc(User executor, Status status);
    List<Task> findByDeadlineBetween(LocalDateTime start, LocalDateTime end);
    List<Task> findByDeadlineBetweenAndExecutor(LocalDateTime start, LocalDateTime end, User executor);
}