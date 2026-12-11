package com.example.project_back.controller;

import com.example.project_back.common.BaseResponse;
import com.example.project_back.dto.request.ShiftTemplateRequest;
import com.example.project_back.dto.response.ShiftTemplateResponse;
import com.example.project_back.service.ShiftTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shifts")
@RequiredArgsConstructor
@Tag(
    name = "Ca làm việc (Shifts)",
    description = "APIs định nghĩa cấu hình ca làm việc (Ca sáng, Ca chiều, Ca tối)")
public class ShiftTemplateController {

  private final ShiftTemplateService shiftTemplateService;

  @GetMapping
  @Operation(summary = "Lấy danh sách các ca làm việc mẫu")
  public BaseResponse<List<ShiftTemplateResponse>> getAllShifts() {
    return BaseResponse.success(shiftTemplateService.getAllShifts());
  }

  @GetMapping("/{id}")
  @Operation(summary = "Lấy chi tiết ca làm việc")
  public BaseResponse<ShiftTemplateResponse> getShiftById(@PathVariable Long id) {
    return BaseResponse.success(shiftTemplateService.getShiftById(id));
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Tạo ca làm việc mới (Chỉ Admin)")
  public BaseResponse<ShiftTemplateResponse> createShift(
      @Valid @RequestBody ShiftTemplateRequest request) {
    return BaseResponse.success(
        shiftTemplateService.createShift(request), "Tạo ca làm việc thành công");
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Cập nhật ca làm việc (Chỉ Admin)")
  public BaseResponse<ShiftTemplateResponse> updateShift(
      @PathVariable Long id, @Valid @RequestBody ShiftTemplateRequest request) {
    return BaseResponse.success(
        shiftTemplateService.updateShift(id, request), "Cập nhật ca làm việc thành công");
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Xóa/Vô hiệu hóa ca làm việc (Chỉ Admin)")
  public BaseResponse<Void> deleteShift(@PathVariable Long id) {
    shiftTemplateService.deleteShift(id);
    return BaseResponse.success(null, "Xóa ca làm việc thành công");
  }
}
