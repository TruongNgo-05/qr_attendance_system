package com.example.project_back.mapper;

import com.example.project_back.dto.request.CreateUserRequest;
import com.example.project_back.dto.response.UserResponse;
import com.example.project_back.entity.User;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

  public UserResponse toResponse(User entity) {
    if (entity == null) return null;
    return UserResponse.builder()
        .id(entity.getId())
        .phone(entity.getPhone())
        .fullName(entity.getFullName())
        .email(entity.getEmail())
        .role(entity.getRole())
        .hourlyRate("ADMIN".equals(entity.getRole()) ? BigDecimal.ZERO : entity.getHourlyRate())
        .avatarUrl(entity.getAvatarUrl())
        .active(entity.getActive())
        .createdAt(entity.getCreatedAt())
        .build();
  }

  public User toEntity(CreateUserRequest request) {
    if (request == null) return null;
    return User.builder()
        .phoneNumber(request.getPhone())
        .fullName(request.getFullName())
        .email(request.getEmail())
        .role(request.getRole() != null ? String.valueOf(request.getRole()) : "EMPLOYEE")
        .hourlyRate(request.getHourlyRate() != null ? request.getHourlyRate() : BigDecimal.ZERO)
        .avatarUrl(request.getAvatarUrl())
        .isActive(true)
        .build();
  }
}
