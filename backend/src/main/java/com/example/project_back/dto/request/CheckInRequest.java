package com.example.project_back.dto.request;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckInRequest {
  private Long shiftAssignmentId;

  @NotBlank(message = "Mã QR chấm công không được để trống")
  private String qrCode;

  @jakarta.validation.constraints.NotNull private BigDecimal latitude;
  @jakarta.validation.constraints.NotNull private BigDecimal longitude;
  @jakarta.validation.constraints.NotNull private BigDecimal accuracyMeters;
  private String note;
}
