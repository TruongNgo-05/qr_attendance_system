package com.example.project_back.controller;
import com.example.project_back.common.BaseResponse;
import com.example.project_back.dto.request.OperationsRequests.Bulk;
import com.example.project_back.service.impl.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
@RestController @RequestMapping("/api/ai-schedules") @PreAuthorize("hasRole('ADMIN')") @RequiredArgsConstructor
public class AiScheduleController {
 private final AiScheduleService ai;
 private final OperationsServiceImpl operations;
 @GetMapping("/config") public Object config(){return BaseResponse.ok(ai.config());}
 @PostMapping("/parse") public Object parse(@Valid @RequestBody AiScheduleService.Parse d){return BaseResponse.ok(ai.parse(d));}
 @PostMapping("/apply") public Object apply(@Valid @RequestBody Bulk d){
   if(d.schedulesToSave().isEmpty())throw new com.example.project_back.exception.AppException(com.example.project_back.exception.ErrorCode.BAD_REQUEST,"Chưa có dòng lịch để nhập.");
   for(var row:d.schedulesToSave())if(row.userId()==null||row.shiftTemplateId()==null||row.shiftDate()==null)
     throw new com.example.project_back.exception.AppException(com.example.project_back.exception.ErrorCode.BAD_REQUEST,"Chọn nhân viên, ca và ngày cho mọi dòng trước khi lưu.");
   return BaseResponse.ok(operations.bulk(d));
 }
}
