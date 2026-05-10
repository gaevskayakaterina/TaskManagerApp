package com.example.taskmanager.repository;


import com.example.taskmanager.models.Message;
import com.example.taskmanager.models.Task;
import com.example.taskmanager.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Integer> {

    void deleteByTaskId(Integer taskId);

    @Query("SELECT m FROM Message m " +
            "LEFT JOIN FETCH m.fileAttachments " +
            "WHERE m.task.id = :taskId " +
            "ORDER BY m.sentAt ASC")
    List<Message> findMessagesByTaskIdWithFileAttachments(@Param("taskId") Integer taskId);

    // Подсчет непрочитанных сообщений в задаче для конкретного пользователя
    @Query("SELECT COUNT(m) FROM Message m WHERE m.task.id = :taskId AND m.author.id != :userId AND m.isRead = false")
    Integer countUnreadMessagesByTaskAndUser(@Param("taskId") Integer taskId, @Param("userId") Integer userId);

    // Получение списка непрочитанных сообщений
    @Query("SELECT m FROM Message m WHERE m.task.id = :taskId AND m.author.id != :userId AND m.isRead = false")
    List<Message> findByTaskIdAndAuthorIdNotAndIsReadFalse(@Param("taskId") Integer taskId, @Param("userId") Integer userId);
}
