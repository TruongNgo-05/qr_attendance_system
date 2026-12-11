package com.example.project_back.entity;

import com.example.project_back.common.BaseEntity;
import com.example.project_back.constant.ShiftStatus;
import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.*;

@Entity
@Table(name = "shift_assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShiftAssignment extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "shift_date", nullable = false)
  private LocalDate shiftDate;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "shift_template_id", nullable = false)
  private ShiftTemplate shiftTemplate;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 20)
  @Builder.Default
  private ShiftStatus status = ShiftStatus.SCHEDULED;

  @Column(name = "note", length = 255)
  private String note;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "assigned_by", nullable = false)
  private User assignedBy;

  @Column(precision = 10, scale = 2)
  private java.math.BigDecimal hourlyRate;

  @Column(precision = 8, scale = 2)
  private java.math.BigDecimal salaryMultiplier;

  private java.time.LocalTime startTime;
  private java.time.LocalTime endTime;
}
