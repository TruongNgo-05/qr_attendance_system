package com.example.project_back.repository;

import com.example.project_back.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
  java.util.List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
}
