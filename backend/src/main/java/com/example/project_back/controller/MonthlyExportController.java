package com.example.project_back.controller;
import com.example.project_back.service.impl.MonthlyWorkbookService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.*;
import java.time.YearMonth;
@RestController @RequestMapping("/api/reports/monthly") @RequiredArgsConstructor
public class MonthlyExportController {
 private final MonthlyWorkbookService service;
 @GetMapping("/export") @PreAuthorize("hasRole('ADMIN')")
 public ResponseEntity<byte[]> export(@RequestParam String month,@RequestParam(required=false) Long userId){
  YearMonth ym;try{ym=YearMonth.parse(month);}catch(Exception e){throw new com.example.project_back.exception.AppException(com.example.project_back.exception.ErrorCode.BAD_REQUEST,"Chọn tháng dạng YYYY-MM.");}
  return ResponseEntity.ok().contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
   .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=bang-cong-"+ym+(userId==null?"-tat-ca":"-NV"+userId)+".xlsx").body(service.export(ym,userId));
 }
}
