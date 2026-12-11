package com.example.project_back.controller;

import com.example.project_back.common.BaseResponse;
import com.example.project_back.dto.request.UpdateSettingRequest;
import com.example.project_back.dto.response.ShopSettingResponse;
import com.example.project_back.service.ShopSettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
@Tag(
    name = "Cài đặt quán (Shop Settings)",
    description = "APIs cấu hình quy tắc chấm công (thời gian ân hạn đi trễ, về sớm, v.v.)")
public class ShopSettingController {

  private final ShopSettingService shopSettingService;

  @GetMapping
  @Operation(summary = "Lấy tất cả cài đặt hệ thống của quán")
  public BaseResponse<List<ShopSettingResponse>> getAllSettings() {
    return BaseResponse.success(shopSettingService.getAllSettings());
  }

  @GetMapping("/{key}")
  @Operation(summary = "Lấy chi tiết một cài đặt theo khóa (key)")
  public BaseResponse<ShopSettingResponse> getSettingByKey(@PathVariable String key) {
    return BaseResponse.success(shopSettingService.getSettingByKey(key));
  }

  @PutMapping("/{key}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Cập nhật giá trị cài đặt (Chỉ Admin)")
  public BaseResponse<ShopSettingResponse> updateSetting(
      @PathVariable String key, @Valid @RequestBody UpdateSettingRequest request) {
    return BaseResponse.success(
        shopSettingService.updateSetting(key, request), "Cập nhật cài đặt thành công");
  }
}
