package com.example.project_back.entity;

import jakarta.persistence.*;
import java.time.*;
import lombok.*;

@Entity
@Table(name = "otp_verifications")
@Getter
@Setter
@NoArgsConstructor
public class OtpVerification {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String phoneNumber;
  private String otpHash;
  private LocalDateTime expiresAt;
  private boolean isUsed;
  private int attempts;
  private LocalDateTime createdAt;
}
