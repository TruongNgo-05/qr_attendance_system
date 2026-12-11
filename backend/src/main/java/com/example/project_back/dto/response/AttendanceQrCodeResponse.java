package com.example.project_back.dto.response;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceQrCodeResponse {
  private String qrCodeToken;
  private String qrCodeData;
  private LocalDateTime generatedAt;
  private LocalDateTime expiresAt;
  private Integer refreshIntervalSeconds;
}
