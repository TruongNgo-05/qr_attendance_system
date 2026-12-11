package com.example.project_back.service;

import com.example.project_back.dto.request.CreateUserRequest;
import com.example.project_back.dto.request.UpdateUserRequest;
import com.example.project_back.dto.response.UserResponse;
import java.util.List;

public interface UserService {
  List<UserResponse> getAllUsers();

  UserResponse getUserById(Long id);

  UserResponse createUser(CreateUserRequest request);

  UserResponse updateUser(Long id, UpdateUserRequest request);

  void deleteUser(Long id);
}
