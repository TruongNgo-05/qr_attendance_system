package com.example.project_back.utils;

import com.example.project_back.repository.ShopSettingRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class QrCodeUtil {
  public static final String SETTING_KEY = "fixed_attendance_qr_nonce";
  private final ShopSettingRepository settings;
  @Value("${qr.secret}") private String qrSecret;

  private String currentNonce() {
    return settings.findBySettingKey(SETTING_KEY)
        .orElseThrow(() -> new IllegalStateException("Thiếu cấu hình QR; kiểm tra migration V3."))
        .getSettingValue();
  }

  @Transactional(readOnly = true)
  public String generateQrToken() {
    String payload = "COFFEE_SHOP_FIXED:" + currentNonce();
    return Base64.getUrlEncoder().withoutPadding()
        .encodeToString((payload + ":" + sign(payload)).getBytes(StandardCharsets.UTF_8));
  }

  @Transactional(readOnly = true)
  public boolean validateQrToken(String token) {
    if (token == null || token.length() > 1024) return false;
    String expected = generateQrToken();
    return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
        token.getBytes(StandardCharsets.UTF_8));
  }

  @Transactional
  public void rotate() {
    var setting = settings.lockBySettingKey(SETTING_KEY)
        .orElseThrow(() -> new IllegalStateException("Thiếu cấu hình QR; kiểm tra migration V3."));
    setting.setSettingValue(UUID.randomUUID().toString());
    settings.saveAndFlush(setting);
  }

  private String sign(String data) {
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(qrSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
      return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception e) { throw new IllegalStateException("Không ký được mã QR", e); }
  }
}
