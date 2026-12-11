package com.example.project_back.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateShiftReplacementRequest {
  @NotNull(message = "Ca làm việc muốn nhờ làm thay không được để trống")
  private Long shiftAssignmentId;

  @NotNull(message = "Nhân viên nhận làm thay không được để trống")
  private Long replacementUserId;

  private String reason;
  private java.time.LocalTime startTime;
  private java.time.LocalTime endTime;
}
