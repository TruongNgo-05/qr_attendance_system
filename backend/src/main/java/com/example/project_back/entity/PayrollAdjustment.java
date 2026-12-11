package com.example.project_back.entity;

import jakarta.persistence.*;
import java.math.*;
import java.time.*;
import lombok.*;

@Entity
@Table(name = "payroll_adjustments")
@Getter
@Setter
@NoArgsConstructor
public class PayrollAdjustment {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long userId;

  @Column(name = "payroll_month")
  private LocalDate month;

  @Column(precision = 14, scale = 2)
  private BigDecimal allowance = BigDecimal.ZERO;

  @Column(precision = 14, scale = 2)
  private BigDecimal deduction = BigDecimal.ZERO;

  @Column(length = 1000)
  private String notes;
}
