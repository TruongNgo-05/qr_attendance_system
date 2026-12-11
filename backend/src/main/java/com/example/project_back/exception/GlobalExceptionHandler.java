package com.example.project_back.exception;

import com.example.project_back.common.BaseResponse;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(AppException.class)
  public ResponseEntity<BaseResponse<Void>> handleAppException(AppException exception) {
    ErrorCode errorCode = exception.getErrorCode();
    BaseResponse<Void> response =
        BaseResponse.error(
            exception.getMessage() != null ? exception.getMessage() : errorCode.getMessage());
    return ResponseEntity.status(errorCode.getHttpStatus()).body(response);
  }

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<BaseResponse<Void>> handleResourceNotFound(
      ResourceNotFoundException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(BaseResponse.error(exception.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<BaseResponse<Map<String, String>>> handleValidationException(
      MethodArgumentNotValidException ex) {
    Map<String, String> errors = new HashMap<>();
    ex.getBindingResult()
        .getAllErrors()
        .forEach(
            error -> {
              String fieldName = ((FieldError) error).getField();
              String errorMessage = error.getDefaultMessage();
              errors.put(fieldName, errorMessage);
            });
    BaseResponse<Map<String, String>> response =
        BaseResponse.<Map<String, String>>builder()
            .success(false)
            .message("Dữ liệu đầu vào không hợp lệ")
            .data(errors)
            .build();
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
  public ResponseEntity<?> denied(Exception e) {
    return ResponseEntity.status(403).body(BaseResponse.error("Bạn không có quyền thao tác."));
  }

  @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
  public ResponseEntity<?> duplicate(Exception e) {
    return ResponseEntity.status(409)
        .body(BaseResponse.error("Dữ liệu trùng hoặc đang được sử dụng."));
  }

  @ExceptionHandler({
    org.springframework.http.converter.HttpMessageNotReadableException.class,
    org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class
  })
  public ResponseEntity<?> invalid(Exception e) {
    return ResponseEntity.badRequest().body(BaseResponse.error("Dữ liệu/ngày giờ không hợp lệ."));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<BaseResponse<Void>> handleGeneralException(Exception exception) {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(BaseResponse.error("Không thể xử lý yêu cầu. Vui lòng liên hệ quản trị."));
  }
}
