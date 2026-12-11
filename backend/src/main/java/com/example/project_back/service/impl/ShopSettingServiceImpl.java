package com.example.project_back.service.impl;

import com.example.project_back.dto.request.UpdateSettingRequest;
import com.example.project_back.dto.response.ShopSettingResponse;
import com.example.project_back.entity.ShopSetting;
import com.example.project_back.exception.ResourceNotFoundException;
import com.example.project_back.mapper.ShopSettingMapper;
import com.example.project_back.repository.ShopSettingRepository;
import com.example.project_back.service.ShopSettingService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ShopSettingServiceImpl implements ShopSettingService {

  private final ShopSettingRepository shopSettingRepository;
  private final ShopSettingMapper shopSettingMapper;

  private void requirePublicSetting(String key) {
    if (com.example.project_back.utils.QrCodeUtil.SETTING_KEY.equals(key) || ShopLocationService.KEY.equals(key) || key.startsWith("allow_auto_approve"))
      throw new com.example.project_back.exception.AppException(
        com.example.project_back.exception.ErrorCode.FORBIDDEN, "Dùng chức năng thay QR dành cho admin.");
  }

  @Override
  @Transactional(readOnly = true)
  public List<ShopSettingResponse> getAllSettings() {
    return shopSettingRepository.findAll().stream()
        .filter(x -> !com.example.project_back.utils.QrCodeUtil.SETTING_KEY.equals(x.getSettingKey()) && !ShopLocationService.KEY.equals(x.getSettingKey()) && !x.getSettingKey().startsWith("allow_auto_approve"))
        .map(shopSettingMapper::toResponse)
        .collect(Collectors.toList());
  }

  @Override
  @Transactional(readOnly = true)
  public ShopSettingResponse getSettingByKey(String key) {
    requirePublicSetting(key);
    ShopSetting setting =
        shopSettingRepository
            .findBySettingKey(key)
            .orElseThrow(() -> new ResourceNotFoundException("ShopSetting", "settingKey", key));
    return shopSettingMapper.toResponse(setting);
  }

  @Override
  @Transactional
  public ShopSettingResponse updateSetting(String key, UpdateSettingRequest request) {
    requirePublicSetting(key);
    ShopSetting setting =
        shopSettingRepository
            .findBySettingKey(key)
            .orElseGet(() -> ShopSetting.builder().settingKey(key).build());

    if (java.util.Set.of(
            "grace_period_late_minutes", "grace_period_early_minutes", "early_check_in_minutes")
        .contains(key)) {
      try {
        int n = Integer.parseInt(request.getSettingValue());
        if (n < 0 || n > 120) throw new NumberFormatException();
      } catch (NumberFormatException e) {
        throw new com.example.project_back.exception.AppException(
            com.example.project_back.exception.ErrorCode.BAD_REQUEST, "Số phút phải từ 0 đến 120.");
      }
    }
    setting.setSettingValue(request.getSettingValue());
    if (request.getDescription() != null) {
      setting.setDescription(request.getDescription());
    }

    return shopSettingMapper.toResponse(shopSettingRepository.save(setting));
  }
}
