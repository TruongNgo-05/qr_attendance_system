package com.example.project_back.entity;

import jakarta.persistence.*;
import java.math.*;
import java.time.*;
import lombok.*;

@Entity
@Table(name = "leave_requests")
@Getter
@Setter
@NoArgsConstructor
public class LeaveRequest {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long userId;
  private Long assignmentId;

  @Column(length = 1000)
  private String reason;

  private String status = "PENDING";
  private LocalDateTime createdAt;
  private Long reviewedBy;
}
