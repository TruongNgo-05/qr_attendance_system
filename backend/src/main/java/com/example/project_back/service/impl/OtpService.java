package com.example.project_back.service.impl;

import com.example.project_back.entity.*;
import com.example.project_back.exception.*;
import com.example.project_back.mapper.UserMapper;
import com.example.project_back.repository.*;
import com.example.project_back.security.JwtTokenProvider;
import java.security.*;
import java.time.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OtpService {
  private final UserRepository users;
  private final OtpVerificationRepository otps;
  private final JavaMailSender mail;
  private final JwtTokenProvider jwt;
  private final UserMapper mapper;
  private final Clock clock;

  @Value("${coffee.otp-pepper}")
  String pepper;

  @Value("${coffee.dev-otp:false}")
  boolean dev;

  @Value("${coffee.mail-from}")
  String from;

  private final SecureRandom random = new SecureRandom();

  private AppException bad(String m) {
    return new AppException(ErrorCode.BAD_REQUEST, m);
  }

  private User user(String id) {
    return users
        .findByIdentifier(id.trim())
        .filter(u -> Boolean.TRUE.equals(u.getActive()))
        .orElseThrow(() -> bad("Không thể đăng nhập bằng thông tin này. Liên hệ admin."));
  }

  private String hash(String code) {
    try {
      var m = Mac.getInstance("HmacSHA256");
      m.init(
          new SecretKeySpec(
              pepper.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256"));
      return HexFormat.of()
          .formatHex(m.doFinal(code.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  @Transactional
  public Map<String, Object> request(String id) {
    var u = user(id);
    users.lockById(u.getId()).orElseThrow();
    var now = LocalDateTime.now(clock);
    var old = otps.findTopByPhoneNumberOrderByIdDesc(u.getPhone());
    if (old.isPresent() && old.get().getCreatedAt().plusSeconds(60).isAfter(now))
      throw bad("Chờ 60 giây trước khi gửi lại OTP.");
    old.ifPresent(x -> x.setUsed(true));
    String code = String.format("%06d", random.nextInt(1000000));
    var o = new OtpVerification();
    o.setPhoneNumber(u.getPhone());
    o.setOtpHash(hash(code));
    o.setCreatedAt(now);
    o.setExpiresAt(now.plusMinutes(5));
    otps.save(o);
    if (!dev) {
      try {
        var m = new SimpleMailMessage();
        m.setFrom(from);
        m.setTo(u.getEmail());
        m.setSubject("Mã đăng nhập quán cà phê");
        m.setText("OTP: " + code + ". Hiệu lực 5 phút. Không chia sẻ mã.");
        mail.send(m);
      } catch (Exception e) {
        throw bad("Chưa gửi được email. Kiểm tra SMTP hoặc thử lại sau.");
      }
    }
    String[] a = u.getEmail().split("@");
    String n = a[0];
    var out = new LinkedHashMap<String, Object>();
    out.put("maskedEmail", n.charAt(0) + "***" + n.charAt(n.length() - 1) + "@" + a[1]);
    out.put("expiresInSeconds", 300);
    out.put("message", "Đã gửi mã xác thực qua email.");
    if (dev) out.put("devCode", code);
    return out;
  }

  @Transactional(noRollbackFor = AppException.class)
  public Map<String, Object> verify(String id, String code) {
    var u = user(id);
    var latest =
        otps.findTopByPhoneNumberOrderByIdDesc(u.getPhone())
            .orElseThrow(() -> bad("Hãy yêu cầu OTP trước."));
    var o = otps.lockById(latest.getId()).orElseThrow();
    if (o.isUsed() || o.getAttempts() >= 5 || !o.getExpiresAt().isAfter(LocalDateTime.now(clock)))
      throw bad("OTP hết hạn, đã dùng hoặc bị khóa.");
    o.setAttempts(o.getAttempts() + 1);
    if (!MessageDigest.isEqual(hash(code).getBytes(), o.getOtpHash().getBytes()))
      throw bad("OTP không đúng. Tối đa 5 lần thử.");
    o.setUsed(true);
    return Map.of(
        "accessToken",
        jwt.generateTokenFromUser(u.getId(), u.getPhone(), u.getRole()),
        "user",
        mapper.toResponse(u));
  }
}
