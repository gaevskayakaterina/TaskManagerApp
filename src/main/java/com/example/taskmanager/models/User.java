package com.example.taskmanager.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table( name= "user", schema = "taskmanager")
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name="username")
    private String username;

    @Column(name="email")
    private String email;

    @Column(name="full_name")
    private String full_name;

    @Column(name="department")
    private String department;

    @Column(name = "is_active", nullable = false)
    private boolean is_active = true;

    @Column(name="created_at")
    private LocalDateTime created_at;

    // 🔐 Пароль — хранится в зашифрованном виде (BCrypt)
    @Column(name = "password", nullable = false)
    private String password;

    // 🎭 Роль пользователя
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role = Role.ROLE_USER; // По умолчанию — обычный пользователь

    @PrePersist
    protected void onCreate() {
        created_at = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return username; // или просто email, если это удобнее
    }

}






