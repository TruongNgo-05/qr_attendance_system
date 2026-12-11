package com.example.project_back.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftTemplateRequest {
  @NotBlank(message = "Mã ca không được để trống")
  private String shiftCode;

  @NotBlank(message = "Tên ca không được để trống")
  private String shiftName;

  @NotNull(message = "Giờ bắt đầu không được để trống")
  @JsonFormat(pattern = "HH:mm")
  private LocalTime startTime;

  @NotNull(message = "Giờ kết thúc không được để trống")
  @JsonFormat(pattern = "HH:mm")
  private LocalTime endTime;

  @Min(value = 1, message = "Số lượng nhân viên tối thiểu là 1")
  private Integer requiredStaff;

  private String color;
  private String description;

  @jakarta.validation.constraints.DecimalMin("0.1")
  @jakarta.validation.constraints.DecimalMax("10")
  private java.math.BigDecimal salaryMultiplier = java.math.BigDecimal.ONE;

  private Boolean active = true;
}
