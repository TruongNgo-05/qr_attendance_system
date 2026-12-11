package com.example.project_back.service.impl;

import com.example.project_back.dto.request.CreateUserRequest;
import com.example.project_back.dto.request.UpdateUserRequest;
import com.example.project_back.dto.response.UserResponse;
import com.example.project_back.entity.User;
import com.example.project_back.exception.AppException;
import com.example.project_back.exception.ErrorCode;
import com.example.project_back.exception.ResourceNotFoundException;
import com.example.project_back.mapper.UserMapper;
import com.example.project_back.repository.UserRepository;
import com.example.project_back.repository.AttendanceRepository;
import com.example.project_back.service.UserService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

  private final UserRepository userRepository;
  private final UserMapper userMapper;
  private final PasswordEncoder passwordEncoder;
  private final AttendanceRepository accountAttendances;
  private final java.time.Clock clock;

  @Override
  @Transactional(readOnly = true)
  public List<UserResponse> getAllUsers() {
    return userRepository.findAll().stream().filter(u -> u.getDeletedAt() == null)
        .map(
            u -> {
              var d = userMapper.toResponse(u);
              if (!com.example.project_back.utils.SecurityUtils.isManagement()) {
                d.setHourlyRate(null);
                d.setEmail(null);
              }
              return d;
            })
        .collect(Collectors.toList());
  }

  @Override
  @Transactional(readOnly = true)
  public UserResponse getUserById(Long id) {
    User user =
        userRepository
            .findById(id)
            .filter(u -> u.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    var d = userMapper.toResponse(user);
    if (!com.example.project_back.utils.SecurityUtils.isManagement()
        && !id.equals(com.example.project_back.utils.SecurityUtils.getCurrentUserId())) {
      d.setHourlyRate(null);
      d.setEmail(null);
    }
    return d;
  }

  @Override
  @Transactional
  public UserResponse createUser(CreateUserRequest request) {
    if (userRepository.existsByPhone(request.getPhone())) {
      throw new AppException(
          ErrorCode.USER_ALREADY_EXISTS, "Số điện thoại này đã được đăng ký trong hệ thống");
    }

    if (userRepository.findByIdentifier(request.getEmail().trim()).isPresent())
      throw new AppException(ErrorCode.USER_ALREADY_EXISTS, "Email đã tồn tại.");
    request.setEmail(request.getEmail().trim().toLowerCase(java.util.Locale.ROOT));
    User user = userMapper.toEntity(request);
    if ("ADMIN".equals(user.getRole())) user.setHourlyRate(java.math.BigDecimal.ZERO);
    user.setPassword(passwordEncoder.encode(java.util.UUID.randomUUID().toString()));
    User saved = userRepository.save(user);
    return userMapper.toResponse(saved);
  }

  @Override
  @Transactional
  public UserResponse updateUser(Long id, UpdateUserRequest request) {
    User user =
        userRepository
            .findById(id)
            .filter(u -> u.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

    if (id.equals(com.example.project_back.utils.SecurityUtils.getCurrentUserId())
        && (Boolean.FALSE.equals(request.getActive())
            || request.getRole() != null && !request.getRole().name().equals(user.getRole())))
      throw new AppException(ErrorCode.BAD_REQUEST, "Không tự khóa hoặc tự đổi vai trò.");
    if (request.getPhone() != null) {
      userRepository
          .findByPhoneNumber(request.getPhone())
          .filter(x -> !x.getId().equals(id))
          .ifPresent(
              x -> {
                throw new AppException(ErrorCode.USER_ALREADY_EXISTS);
              });
      user.setPhone(request.getPhone());
    }
    if (request.getEmail() != null) {
      userRepository
          .findByIdentifier(request.getEmail().trim())
          .filter(x -> !x.getId().equals(id))
          .ifPresent(
              x -> {
                throw new AppException(ErrorCode.USER_ALREADY_EXISTS, "Email đã tồn tại.");
              });
      request.setEmail(request.getEmail().trim().toLowerCase(java.util.Locale.ROOT));
    }
    if (StringUtils.hasText(request.getFullName())) {
      user.setFullName(request.getFullName());
    }
    if (StringUtils.hasText(request.getEmail())) {
      user.setEmail(request.getEmail());
    }
    if (StringUtils.hasText(request.getPassword())) {
      user.setPassword(passwordEncoder.encode(request.getPassword()));
    }
    if (request.getRole() != null) {
      user.setRole(request.getRole().name());
    }
    if (request.getHourlyRate() != null) {
      user.setHourlyRate(request.getHourlyRate());
    }
    if (request.getAvatarUrl() != null) {
      user.setAvatarUrl(request.getAvatarUrl());
    }
    if (request.getActive() != null) {
      user.setActive(request.getActive());
    }

    if ("ADMIN".equals(user.getRole())) user.setHourlyRate(java.math.BigDecimal.ZERO);
    return userMapper.toResponse(userRepository.save(user));
  }

  @Override
  @Transactional
  public void deleteUser(Long id) {
    User user =
        userRepository
            .findById(id)
            .filter(u -> u.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    if (id.equals(com.example.project_back.utils.SecurityUtils.getCurrentUserId()))
      throw new AppException(ErrorCode.BAD_REQUEST, "Không thể xóa tài khoản đang đăng nhập.");
    if (accountAttendances.findTopByUserIdAndStatusOrderByCheckInTimeDesc(id,
        com.example.project_back.constant.AttendanceStatus.CHECKED_IN).isPresent())
      throw new AppException(ErrorCode.BAD_REQUEST,"Nhân viên đang trong ca. Chốt công trước khi xóa tài khoản.");
    user.setActive(false);
    user.setDeletedAt(java.time.LocalDateTime.now(clock));
    userRepository.save(user);
  }
}
