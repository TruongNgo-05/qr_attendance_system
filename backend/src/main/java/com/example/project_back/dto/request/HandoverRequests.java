package com.example.project_back.dto.request;

import jakarta.validation.constraints.*;
public class HandoverRequests {
  public record Create(@NotNull Long replacementUserId, @NotBlank @Size(max=255) String reason) {}
  public record Finish(@NotBlank @Size(max=1024) String qrCode, @NotNull java.math.BigDecimal latitude, @NotNull java.math.BigDecimal longitude, @NotNull java.math.BigDecimal accuracyMeters) {}
}
