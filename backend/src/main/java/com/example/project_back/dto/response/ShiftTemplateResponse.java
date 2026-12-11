package com.example.project_back.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftTemplateResponse {
  private Long id;
  private java.math.BigDecimal salaryMultiplier;
  private String shiftCode;
  private String shiftName;

  @JsonFormat(pattern = "HH:mm")
  private LocalTime startTime;

  @JsonFormat(pattern = "HH:mm")
  private LocalTime endTime;

  private Integer requiredStaff;
  private String color;
  private String description;
  private Boolean active;
}
