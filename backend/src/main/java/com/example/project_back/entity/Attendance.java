package com.example.project_back.entity;

import com.example.project_back.common.BaseEntity;
import com.example.project_back.constant.AttendanceStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "attendances")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Attendance extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "shift_assignment_id")
  private ShiftAssignment shiftAssignment;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "shift_template_id", nullable = false)
  private ShiftTemplate shiftTemplate;

  @Column(name = "work_date", nullable = false)
  private LocalDate workDate;

  @Column(name = "check_in_time", nullable = false)
  private LocalDateTime checkInTime;

  @Column(name = "check_out_time")
  private LocalDateTime checkOutTime;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 20)
  @Builder.Default
  private AttendanceStatus status = AttendanceStatus.CHECKED_IN;

  @Column(name = "late_minutes", nullable = false)
  @Builder.Default
  private Integer lateMinutes = 0;

  @Column(name = "early_minutes", nullable = false)
  @Builder.Default
  private Integer earlyMinutes = 0;

  @Column(name = "total_work_hours", nullable = false, precision = 12, scale = 4)
  @Builder.Default
  private BigDecimal totalWorkHours = BigDecimal.ZERO;

  @Column(name = "overtime_hours", nullable = false, precision = 5, scale = 2)
  @Builder.Default
  private BigDecimal overtimeHours = BigDecimal.ZERO;

  @Column(name = "is_adjusted", nullable = false)
  @Builder.Default
  private Boolean isAdjusted = false;

  @Column(precision = 10, scale = 2)
  private java.math.BigDecimal hourlyRate;

  @Column(precision = 8, scale = 2)
  private java.math.BigDecimal salaryMultiplier;

  @Column(length = 1000)
  private String notes;
}
