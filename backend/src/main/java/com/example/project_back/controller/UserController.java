package com.example.project_back.controller;

import com.example.project_back.common.BaseResponse;
import com.example.project_back.dto.request.CreateUserRequest;
import com.example.project_back.dto.request.UpdateUserRequest;
import com.example.project_back.dto.response.UserResponse;
import com.example.project_back.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Nhân viên (Users)", description = "APIs quản lý nhân sự quán nước")
public class UserController {

  private final UserService userService;

  @GetMapping
  @Operation(summary = "Lấy danh sách tất cả nhân viên")
  public BaseResponse<List<UserResponse>> getAllUsers() {
    return BaseResponse.success(userService.getAllUsers());
  }

  @GetMapping("/{id}")
  @Operation(summary = "Lấy chi tiết nhân viên theo ID")
  public BaseResponse<UserResponse> getUserById(@PathVariable Long id) {
    return BaseResponse.success(userService.getUserById(id));
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Thêm nhân viên mới (Chỉ Admin)")
  public BaseResponse<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
    return BaseResponse.success(userService.createUser(request), "Thêm nhân viên thành công");
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Cập nhật thông tin nhân viên (Chỉ Admin)")
  public BaseResponse<UserResponse> updateUser(
      @PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
    return BaseResponse.success(
        userService.updateUser(id, request), "Cập nhật nhân viên thành công");
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Xóa tài khoản khỏi danh sách (Chỉ Admin), giữ lịch sử công/lương")
  public BaseResponse<Void> deleteUser(@PathVariable Long id) {
    userService.deleteUser(id);
    return BaseResponse.success(null, "Đã xóa tài khoản khỏi danh sách");
  }
}
