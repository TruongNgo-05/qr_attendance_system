package com.example.project_back.controller;

import com.example.project_back.common.BaseResponse;
import com.example.project_back.dto.request.CheckInRequest;
import com.example.project_back.dto.request.CheckOutRequest;
import com.example.project_back.dto.response.AttendanceQrCodeResponse;
import com.example.project_back.dto.response.AttendanceResponse;
import com.example.project_back.service.AttendanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/attendances")
@RequiredArgsConstructor
@Tag(
    name = "Chấm công (Attendance)",
    description = "APIs chấm công bằng mã QR cố định và quản lý lịch sử đi làm")
public class AttendanceController {

  private final AttendanceService attendanceService;
  private final com.example.project_back.utils.QrCodeUtil qr;

  @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/qr")
  @Operation(
      summary = "Lấy mã QR cố định của quán")
  public BaseResponse<AttendanceQrCodeResponse> getQrCode() {
    return BaseResponse.success(attendanceService.generateCurrentQrCode());
  }

  @PostMapping("/qr/rotate")
  @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
  @org.springframework.transaction.annotation.Transactional
  @Operation(summary = "Admin thay mã QR cố định; vô hiệu mã cũ")
  public BaseResponse<AttendanceQrCodeResponse> rotateQrCode() {
    qr.rotate();
    return BaseResponse.success(attendanceService.generateCurrentQrCode(), "Đã thay mã QR. Mã cũ không còn hiệu lực.");
  }

  @org.springframework.security.access.prepost.PreAuthorize("hasRole('EMPLOYEE')")
  @PostMapping("/check-in")
  @Operation(summary = "Nhân viên quét mã QR để Check-In vào ca")
  public BaseResponse<AttendanceResponse> checkIn(@Valid @RequestBody CheckInRequest request) {
    return BaseResponse.success(attendanceService.checkIn(request), "Check-in thành công");
  }

  @org.springframework.security.access.prepost.PreAuthorize("hasRole('EMPLOYEE')")
  @PostMapping("/check-out")
  @Operation(summary = "Nhân viên Check-Out kết thúc ca làm")
  public BaseResponse<AttendanceResponse> checkOut(@Valid @RequestBody CheckOutRequest request) {
    return BaseResponse.success(attendanceService.checkOut(request), "Check-out thành công");
  }

  @GetMapping
  @Operation(summary = "Lấy danh sách lịch sử chấm công")
  public BaseResponse<List<AttendanceResponse>> getAttendances(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate fromDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate toDate,
      @RequestParam(required = false) Long userId) {
    return BaseResponse.success(attendanceService.getAttendances(fromDate, toDate, userId));
  }

  @GetMapping("/active")
  @Operation(summary = "Lấy trạng thái ca làm việc đang check-in của nhân viên")
  public BaseResponse<AttendanceResponse> getActiveAttendance(
      @RequestParam(required = false) Long userId) {
    return BaseResponse.success(attendanceService.getActiveAttendance(userId));
  }
}
