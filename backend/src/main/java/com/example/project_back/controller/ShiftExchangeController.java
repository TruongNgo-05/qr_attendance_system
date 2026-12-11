package com.example.project_back.controller;

import com.example.project_back.common.BaseResponse;
import com.example.project_back.dto.request.CreateShiftExchangeRequest;
import com.example.project_back.dto.request.CreateShiftReplacementRequest;
import com.example.project_back.dto.request.PartnerDecisionRequest;
import com.example.project_back.dto.response.ShiftExchangeResponse;
import com.example.project_back.dto.response.ShiftReplacementResponse;
import com.example.project_back.service.ShiftExchangeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shift-exchanges")
@RequiredArgsConstructor
@Tag(
    name = "Đổi ca & Làm thay (Shift Exchanges)",
    description =
        "APIs đổi ca và nhờ làm thay trực tiếp giữa các nhân viên (Nhân viên tự gửi và phản hồi trực tiếp)")
public class ShiftExchangeController {

  private final ShiftExchangeService shiftExchangeService;

  @org.springframework.security.access.prepost.PreAuthorize("hasRole('EMPLOYEE')")
  @PostMapping
  @Operation(summary = "Tạo yêu cầu đổi ca trực tiếp với đồng nghiệp")
  public BaseResponse<ShiftExchangeResponse> createExchange(
      @Valid @RequestBody CreateShiftExchangeRequest request) {
    return BaseResponse.success(
        shiftExchangeService.createExchangeRequest(request), "Tạo yêu cầu đổi ca thành công");
  }

  @org.springframework.security.access.prepost.PreAuthorize("hasRole('EMPLOYEE')")
  @PutMapping("/{id}/respond")
  @Operation(
      summary =
          "Đồng nghiệp phản hồi yêu cầu đổi ca (Đồng ý -> tự cập nhật lịch hợp lệ)")
  public BaseResponse<ShiftExchangeResponse> respondToExchange(
      @PathVariable Long id, @Valid @RequestBody PartnerDecisionRequest request) {
    return BaseResponse.success(
        shiftExchangeService.respondToExchangeRequest(id, request), "Đã xử lý yêu cầu đổi ca");
  }

  @org.springframework.security.access.prepost.PreAuthorize("hasRole('EMPLOYEE')")
  @PostMapping("/replacements")
  @Operation(summary = "Tạo yêu cầu nhờ đồng nghiệp làm thay ca")
  public BaseResponse<ShiftReplacementResponse> createReplacement(
      @Valid @RequestBody CreateShiftReplacementRequest request) {
    return BaseResponse.success(
        shiftExchangeService.createReplacementRequest(request), "Tạo yêu cầu làm thay thành công");
  }

  @org.springframework.security.access.prepost.PreAuthorize("hasRole('EMPLOYEE')")
  @PutMapping("/replacements/{id}/respond")
  @Operation(
      summary =
          "Đồng nghiệp phản hồi yêu cầu làm thay (Đồng ý -> tự cập nhật lịch hợp lệ)")
  public BaseResponse<ShiftReplacementResponse> respondToReplacement(
      @PathVariable Long id, @Valid @RequestBody PartnerDecisionRequest request) {
    return BaseResponse.success(
        shiftExchangeService.respondToReplacementRequest(id, request), "Đã xử lý yêu cầu làm thay");
  }

  @GetMapping("/my")
  @Operation(summary = "Lấy danh sách các yêu cầu đổi ca của tôi (cả gửi đi và nhận được)")
  public BaseResponse<List<ShiftExchangeResponse>> getMyExchanges() {
    return BaseResponse.success(shiftExchangeService.getMyExchangeRequests());
  }

  @GetMapping("/my-replacements")
  @Operation(summary = "Lấy danh sách các yêu cầu làm thay của tôi (cả gửi đi và nhận được)")
  public BaseResponse<List<ShiftReplacementResponse>> getMyReplacements() {
    return BaseResponse.success(shiftExchangeService.getMyReplacementRequests());
  }

  @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/all")
  @Operation(summary = "Xem toàn bộ lịch sử các yêu cầu đổi ca của quán")
  public BaseResponse<List<ShiftExchangeResponse>> getAllExchanges() {
    return BaseResponse.success(shiftExchangeService.getAllExchangeRequests());
  }

  @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/all-replacements")
  @Operation(summary = "Xem toàn bộ lịch sử các yêu cầu làm thay của quán")
  public BaseResponse<List<ShiftReplacementResponse>> getAllReplacements() {
    return BaseResponse.success(shiftExchangeService.getAllReplacementRequests());
  }
}
