package com.example.project_back.entity;

import com.example.project_back.common.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "phone_number", nullable = false, unique = true, length = 15)
  private String phoneNumber;

  @Column(name = "email", nullable = false, unique = true, length = 100)
  private String email;

  @Column(name = "password", nullable = false, length = 255)
  private String password;

  @Column(name = "full_name", nullable = false, length = 100)
  private String fullName;

  @Column(name = "role", nullable = false, length = 20)
  @Builder.Default
  private String role = "EMPLOYEE"; // 'ADMIN', 'EMPLOYEE'

  @Column(name = "is_active", nullable = false)
  @Builder.Default
  private Boolean isActive = true;

  @Column(name = "avatar_url", length = 255)
  private String avatarUrl;

  @Column(name = "hourly_rate", nullable = false, precision = 10, scale = 2)
  @Builder.Default
  private BigDecimal hourlyRate = BigDecimal.ZERO;

  @Column(name = "position", length = 50)
  private String position;

  private java.time.LocalDateTime deletedAt;

  public String getPhone() {
    return this.phoneNumber;
  }

  public void setPhone(String phone) {
    this.phoneNumber = phone;
  }

  public Boolean getActive() {
    return this.isActive;
  }

  public void setActive(Boolean active) {
    this.isActive = active;
  }
}
