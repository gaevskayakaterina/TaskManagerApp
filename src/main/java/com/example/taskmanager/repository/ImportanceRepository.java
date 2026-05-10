package com.example.taskmanager.repository;

import com.example.taskmanager.models.Importance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

public interface ImportanceRepository extends JpaRepository<Importance, Integer>{
}
