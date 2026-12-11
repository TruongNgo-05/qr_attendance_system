package com.example.project_back.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SecretValidation {
  @Value("${jwt.secret}")
  String jwt;

  @Value("${qr.secret}")
  String qr;

  @Value("${coffee.otp-pepper}")
  String pepper;

  @PostConstruct
  void validate() {
    for (String x : java.util.List.of(jwt, qr, pepper))
      if (x.getBytes(java.nio.charset.StandardCharsets.UTF_8).length < 32)
        throw new IllegalStateException(
            "JWT_SECRET, QR_SECRET, OTP_PEPPER phải dài ít nhất 32 byte.");
  }
}
