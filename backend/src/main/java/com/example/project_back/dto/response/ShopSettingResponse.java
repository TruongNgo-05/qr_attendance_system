package com.example.project_back.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopSettingResponse {
  private Long id;
  private String settingKey;
  private String settingValue;
  private String description;
}
