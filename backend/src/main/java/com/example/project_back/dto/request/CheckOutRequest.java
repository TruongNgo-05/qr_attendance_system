package com.example.project_back.dto.request;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckOutRequest {
  @NotNull(message = "ID chấm công không được để trống")
  private Long attendanceId;

  private String qrCode;
  @jakarta.validation.constraints.NotNull private BigDecimal latitude;
  @jakarta.validation.constraints.NotNull private BigDecimal longitude;
  @jakarta.validation.constraints.NotNull private BigDecimal accuracyMeters;
  private String note;
}
