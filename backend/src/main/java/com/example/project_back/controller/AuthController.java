package com.example.project_back.controller;

import com.example.project_back.common.BaseResponse;
import com.example.project_back.dto.response.UserResponse;
import com.example.project_back.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(
    name = "Xác thực (Authentication)",
    description = "APIs đăng nhập và lấy thông tin phiên làm việc")
public class AuthController {

  private final AuthService authService;

  @GetMapping("/me")
  @Operation(summary = "Lấy thông tin tài khoản đang đăng nhập")
  public BaseResponse<UserResponse> getCurrentUser() {
    UserResponse response = authService.getCurrentUserProfile();
    return BaseResponse.success(response);
  }
}
