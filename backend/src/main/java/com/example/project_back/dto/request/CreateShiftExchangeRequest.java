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
public class CreateShiftExchangeRequest {
  @NotNull(message = "Ca làm việc muốn đổi của bạn không được để trống")
  private Long requesterShiftId;

  @NotNull(message = "Nhân viên muốn đổi ca cùng không được để trống")
  private Long targetUserId;

  @NotNull(message = "Ca làm việc của đồng nghiệp muốn đổi không được để trống")
  private Long targetShiftId;

  private String reason;
}
