package com.example.project_back.entity;

import com.example.project_back.common.BaseEntity;
import jakarta.persistence.*;
import java.time.LocalTime;
import lombok.*;

@Entity
@Table(name = "shift_templates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShiftTemplate extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "name", nullable = false, length = 50)
  private String name;

  @Column(name = "code", nullable = false, unique = true, length = 20)
  private String code;

  @Column(name = "start_time", nullable = false)
  private LocalTime startTime;

  @Column(name = "planned_end_time")
  private LocalTime plannedEndTime;

  @Column(name = "is_flexible_end", nullable = false)
  @Builder.Default
  private Boolean isFlexibleEnd = false;

  @Column(name = "default_employees_required", nullable = false)
  @Builder.Default
  private Integer defaultEmployeesRequired = 1;

  @Column(name = "color_code", nullable = false, length = 10)
  @Builder.Default
  private String colorCode = "#3B82F6";

  @Column(name = "is_active", nullable = false)
  @Builder.Default
  private Boolean isActive = true;

  @Column(length = 255)
  private String description;

  @Builder.Default
  @Column(precision = 8, scale = 2)
  private java.math.BigDecimal salaryMultiplier = java.math.BigDecimal.ONE;

  public String getShiftName() {
    return name;
  }

  public void setShiftName(String x) {
    name = x;
  }

  public String getShiftCode() {
    return code;
  }

  public void setShiftCode(String x) {
    code = x;
  }

  public LocalTime getEndTime() {
    return plannedEndTime == null ? LocalTime.of(23, 0) : plannedEndTime;
  }

  public void setEndTime(LocalTime x) {
    plannedEndTime = x;
  }

  public Integer getRequiredStaff() {
    return defaultEmployeesRequired;
  }

  public void setRequiredStaff(Integer x) {
    defaultEmployeesRequired = x;
  }

  public String getColor() {
    return colorCode;
  }

  public void setColor(String x) {
    colorCode = x;
  }

  public Boolean getActive() {
    return isActive;
  }

  public void setActive(Boolean x) {
    isActive = x;
  }
}
