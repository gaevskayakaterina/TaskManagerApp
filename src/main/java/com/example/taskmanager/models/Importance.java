package com.example.taskmanager.models;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "importance", schema = "taskmanager")
@Getter
@Setter
public class Importance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name;

    @Column(name = "sort_order", nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer sort_order;

    @Column(name = "description", length = 255)
    private String description;

    @Override
    public String toString() {
        return name;
    }
}

