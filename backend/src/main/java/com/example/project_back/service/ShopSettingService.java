package com.example.project_back.service;

import com.example.project_back.dto.request.UpdateSettingRequest;
import com.example.project_back.dto.response.ShopSettingResponse;
import java.util.List;

public interface ShopSettingService {
  List<ShopSettingResponse> getAllSettings();

  ShopSettingResponse getSettingByKey(String key);

  ShopSettingResponse updateSetting(String key, UpdateSettingRequest request);
}
