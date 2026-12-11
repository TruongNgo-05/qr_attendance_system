package com.example.project_back.entity;

import jakarta.persistence.*;
import java.math.*;
import java.time.*;
import lombok.*;

@Entity
@Table(name = "attendance_adjustments")
@Getter
@Setter
@NoArgsConstructor
public class AttendanceAdjustment {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long attendanceId;
  private Long adjustedBy;
  private LocalDateTime originalCheckIn;
  private LocalDateTime originalCheckOut;
  private LocalDateTime newCheckIn;
  private LocalDateTime newCheckOut;
  private BigDecimal originalTotalHours;
  private BigDecimal newTotalHours;

  @Column(columnDefinition = "TEXT")
  private String reason;

  private LocalDateTime createdAt;
}
