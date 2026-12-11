package com.example.project_back.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
  private Long id;
  private String phone;
  private String fullName;
  private String email;
  private String role;
  private BigDecimal hourlyRate;
  private String avatarUrl;
  private Boolean active;
  private LocalDateTime createdAt;
}
