package com.example.project_back.service;

import com.example.project_back.dto.response.UserResponse;

public interface AuthService {
  UserResponse getCurrentUserProfile();
}
