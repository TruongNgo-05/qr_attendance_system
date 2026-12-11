package com.example.project_back.exception;

public class ResourceNotFoundException extends RuntimeException {
  public ResourceNotFoundException(String message) {
    super(message);
  }

  public ResourceNotFoundException(String entity, String field, Object value) {
    super(entity + " không tồn tại: " + value);
  }
}
