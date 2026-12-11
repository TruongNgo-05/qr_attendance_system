package com.example.project_back.dto.request;

import com.example.project_back.constant.RoleConstant;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest {
  private String fullName;
  @jakarta.validation.constraints.Email private String email;

  @jakarta.validation.constraints.Pattern(regexp = "^0[35789][0-9]{8}$")
  private String phone;

  private String password;
  private RoleConstant role;

  @jakarta.validation.constraints.DecimalMin("0")
  @jakarta.validation.constraints.DecimalMax("10000000")
  private BigDecimal hourlyRate;

  private String avatarUrl;
  private Boolean active;
}
