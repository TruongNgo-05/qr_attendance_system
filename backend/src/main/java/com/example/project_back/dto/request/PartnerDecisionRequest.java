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
public class PartnerDecisionRequest {
  @NotNull(message = "Quyết định đồng ý hay từ chối là bắt buộc")
  private Boolean accept;

  private String responseNote;
}
