package com.example.project_back.mapper;

import com.example.project_back.dto.response.ShopSettingResponse;
import com.example.project_back.entity.ShopSetting;
import org.springframework.stereotype.Component;

@Component
public class ShopSettingMapper {

  public ShopSettingResponse toResponse(ShopSetting entity) {
    if (entity == null) return null;
    return ShopSettingResponse.builder()
        .id(entity.getId())
        .settingKey(entity.getSettingKey())
        .settingValue(entity.getSettingValue())
        .description(entity.getDescription())
        .build();
  }
}
