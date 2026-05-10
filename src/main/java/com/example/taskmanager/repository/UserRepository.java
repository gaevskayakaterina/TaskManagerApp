package com.example.taskmanager.repository;
import com.example.taskmanager.models.Task;
import com.example.taskmanager.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Integer>{
    User findByUsername (String username);
    User findByEmail (String email);
    List<User> findAll();
}
