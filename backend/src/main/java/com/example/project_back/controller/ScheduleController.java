package com.example.project_back.controller;

import com.example.project_back.common.BaseResponse;
import com.example.project_back.dto.request.AssignShiftRequest;
import com.example.project_back.dto.request.BulkAssignShiftRequest;
import com.example.project_back.dto.response.ShiftAssignmentResponse;
import com.example.project_back.dto.response.StaffShiftCountResponse;
import com.example.project_back.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
@Tag(
    name = "Phân ca làm việc (Schedules)",
    description = "APIs xếp lịch phân ca và thống kê số ca làm việc hàng tuần cho nhân viên")
public class ScheduleController {

  private final ScheduleService scheduleService;

  @GetMapping
  @Operation(summary = "Lấy danh sách phân ca theo khoảng ngày hoặc nhân viên")
  public BaseResponse<List<ShiftAssignmentResponse>> getAssignments(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate fromDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate toDate,
      @RequestParam(required = false) Long userId) {
    return BaseResponse.success(scheduleService.getAssignments(fromDate, toDate, userId));
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Phân ca cho một nhân viên")
  public BaseResponse<ShiftAssignmentResponse> assignShift(
      @Valid @RequestBody AssignShiftRequest request) {
    return BaseResponse.success(scheduleService.assignShift(request), "Phân ca thành công");
  }

  @PostMapping("/bulk")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Phân ca hàng loạt theo tuần hoặc từ ảnh nhận diện AI")
  public BaseResponse<List<ShiftAssignmentResponse>> bulkAssign(
      @Valid @RequestBody BulkAssignShiftRequest request) {
    return BaseResponse.success(
        scheduleService.bulkAssign(request), "Phân ca hàng loạt thành công");
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Xóa phân ca")
  public BaseResponse<Void> deleteAssignment(@PathVariable Long id) {
    scheduleService.deleteAssignment(id);
    return BaseResponse.success(null, "Xóa phân ca thành công");
  }

  @GetMapping("/weekly-staff-counts")
  @Operation(
      summary = "Tổng hợp số ca làm việc của mỗi nhân viên trong tuần (Chỉ hiển thị tổng số ca)")
  public BaseResponse<List<StaffShiftCountResponse>> getWeeklyStaffShiftCounts(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate date) {
    return BaseResponse.success(scheduleService.getWeeklyStaffShiftCounts(date));
  }
}
