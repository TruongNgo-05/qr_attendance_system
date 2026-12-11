package com.example.project_back.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
  BAD_REQUEST("Dữ liệu không hợp lệ", HttpStatus.BAD_REQUEST),
  USER_NOT_FOUND("Không có nhân viên", HttpStatus.NOT_FOUND),
  USER_ALREADY_EXISTS("Dữ liệu trùng", HttpStatus.CONFLICT),
  FORBIDDEN("Không có quyền", HttpStatus.FORBIDDEN),
  QR_CODE_INVALID("QR không hợp lệ", HttpStatus.BAD_REQUEST),
  ATTENDANCE_ALREADY_EXISTS("Đã chấm công", HttpStatus.BAD_REQUEST),
  INVALID_CREDENTIALS("Không xác thực được", HttpStatus.UNAUTHORIZED),
  UNCATEGORIZED_EXCEPTION("Lỗi hệ thống không xác định", HttpStatus.INTERNAL_SERVER_ERROR),
  INVALID_KEY("Dữ liệu không hợp lệ", HttpStatus.BAD_REQUEST),
  USER_NOT_EXISTED("Người dùng không tồn tại", HttpStatus.NOT_FOUND),
  USER_EXISTED("Số điện thoại đã được đăng ký", HttpStatus.BAD_REQUEST),
  UNAUTHENTICATED("Chưa xác thực hoặc token hết hạn", HttpStatus.UNAUTHORIZED),
  UNAUTHORIZED("Bạn không có quyền thực hiện thao tác này", HttpStatus.FORBIDDEN),
  SHIFT_NOT_FOUND("Không tìm thấy ca làm việc", HttpStatus.NOT_FOUND),
  SHIFT_ALREADY_ASSIGNED("Nhân viên đã được xếp ca trong khung giờ này", HttpStatus.BAD_REQUEST),
  ATTENDANCE_NOT_FOUND("Không tìm thấy lượt chấm công", HttpStatus.NOT_FOUND),
  ALREADY_CHECKED_IN("Nhân viên đang trong ca làm việc, chưa checkout", HttpStatus.BAD_REQUEST),
  EXCHANGE_REQUEST_INVALID("Yêu cầu đổi ca không hợp lệ", HttpStatus.BAD_REQUEST);

  private final String message;
  private final HttpStatus httpStatus;

  ErrorCode(String message, HttpStatus httpStatus) {
    this.message = message;
    this.httpStatus = httpStatus;
  }
}
