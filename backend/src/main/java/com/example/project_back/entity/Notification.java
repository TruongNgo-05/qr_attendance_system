package com.example.project_back.entity;

import jakarta.persistence.*;
import java.math.*;
import java.time.*;
import lombok.*;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
public class Notification {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long userId;
  private String title;

  @Column(columnDefinition = "TEXT")
  private String content;

  private String type;
  private Long referenceId;
  private boolean isRead;
  private LocalDateTime createdAt;
}
