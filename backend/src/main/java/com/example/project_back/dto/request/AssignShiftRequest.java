package com.example.project_back.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignShiftRequest {
  @NotNull(message = "ID nhân viên không được để trống")
  private Long userId;

  @NotNull(message = "ID ca làm việc không được để trống")
  private Long shiftTemplateId;

  @NotNull(message = "Ngày làm việc không được để trống")
  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate workDate;

  private String note;
}
