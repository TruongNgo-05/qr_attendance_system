package com.example.project_back.constant;

public enum RequestStatus {
  PENDING_PARTNER, // Chờ nhân viên đối tác xác nhận
  PENDING_ADMIN,
  REJECTED_ADMIN,
  APPROVED, // Đã đổi/làm thay thành công (nhân viên đồng ý trực tiếp, không cần admin)
  REJECTED_PARTNER, // Nhân viên đối tác từ chối
  CANCELLED // Người gửi yêu cầu hủy
}
