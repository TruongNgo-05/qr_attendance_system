package com.example.project_back.service.impl;

import com.example.project_back.dto.response.UserResponse;
import com.example.project_back.mapper.UserMapper;
import com.example.project_back.repository.UserRepository;
import com.example.project_back.service.AuthService;
import com.example.project_back.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
  private final UserRepository users;
  private final UserMapper mapper;

  @Transactional(readOnly = true)
  public UserResponse getCurrentUserProfile() {
    return mapper.toResponse(users.findById(SecurityUtils.getCurrentUserId()).orElseThrow());
  }
}
