package com.example.project_back.dto.request;

import com.example.project_back.constant.RoleConstant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {
  @NotBlank(message = "Số điện thoại không được để trống")
  @Pattern(regexp = "^0[35789][0-9]{8}$", message = "Số điện thoại không đúng định dạng")
  private String phone;

  @NotBlank(message = "Họ và tên không được để trống")
  private String fullName;

  @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Email
  private String email;

  private String password;

  @NotNull(message = "Vai trò không được để trống")
  private RoleConstant role;


  @NotNull
  @jakarta.validation.constraints.DecimalMin("0")
  @jakarta.validation.constraints.DecimalMax("10000000")
  private BigDecimal hourlyRate;

  private String avatarUrl;
}
