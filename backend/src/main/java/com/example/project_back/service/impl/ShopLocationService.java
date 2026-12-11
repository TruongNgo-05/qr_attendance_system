package com.example.project_back.service.impl;

import com.example.project_back.entity.ShopSetting;
import com.example.project_back.exception.*;
import com.example.project_back.repository.ShopSettingRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ShopLocationService {
  public static final String KEY = "attendance_geo_center";
  private final ShopSettingRepository settings;
  private final ObjectMapper json;
  public record Center(BigDecimal latitude, BigDecimal longitude) {}
  AppException bad(String text) { return new AppException(ErrorCode.BAD_REQUEST, text); }
  void coordinates(BigDecimal lat, BigDecimal lon) {
    if (lat == null || lon == null || lat.abs().compareTo(BigDecimal.valueOf(90)) > 0
        || lon.abs().compareTo(BigDecimal.valueOf(180)) > 0) throw bad("Tọa độ GPS không hợp lệ.");
  }
  @Transactional(readOnly=true)
  public Map<String,Object> get() {
    String value = settings.findBySettingKey(KEY).map(ShopSetting::getSettingValue).orElse("");
    if (value.isBlank()) return Map.of("configured",false,"radiusMeters",5);
    try { var center = json.readValue(value, Center.class);
      return Map.of("configured",true,"radiusMeters",5,"latitude",center.latitude(),"longitude",center.longitude());
    } catch (Exception e) { throw bad("Cấu hình tâm GPS bị lỗi. Admin cần lưu lại địa điểm quán."); }
  }
  @Transactional
  public Object save(Center center) {
    coordinates(center.latitude(), center.longitude());
    var row = settings.lockBySettingKey(KEY).orElseThrow(() -> bad("Cần chạy migration V7 trước."));
    try { row.setSettingValue(json.writeValueAsString(center)); settings.save(row); }
    catch (Exception e) { throw bad("Không lưu được tâm GPS."); }
    return get();
  }
  @Transactional(readOnly=true)
  public void requireInside(BigDecimal latitude, BigDecimal longitude, BigDecimal accuracy) {
    coordinates(latitude,longitude);
    var config = get();
    if (!Boolean.TRUE.equals(config.get("configured"))) throw bad("Admin chưa chọn tâm địa điểm quán.");
    double distance = distanceMeters(((BigDecimal)config.get("latitude")).doubleValue(),
      ((BigDecimal)config.get("longitude")).doubleValue(),latitude.doubleValue(),longitude.doubleValue());
    if (distance > 5.0) throw bad("Bạn đang ngoài vùng chấm công");
    if (accuracy == null || accuracy.signum() <= 0 || accuracy.compareTo(BigDecimal.valueOf(5)) > 0)
      throw bad("GPS chưa đủ chính xác trong 5m. Bật vị trí chính xác và thử lại.");
  }
  public static double distanceMeters(double lat1,double lon1,double lat2,double lon2) {
    double a = Math.pow(Math.sin(Math.toRadians(lat2-lat1)/2),2)
      + Math.cos(Math.toRadians(lat1))*Math.cos(Math.toRadians(lat2))*Math.pow(Math.sin(Math.toRadians(lon2-lon1)/2),2);
    return 6371000 * 2 * Math.atan2(Math.sqrt(Math.min(1,a)),Math.sqrt(Math.max(0,1-a)));
  }
}
