package com.example.project_back.controller;

import com.example.project_back.common.BaseResponse;
import com.example.project_back.dto.request.OperationsRequests.*;
import com.example.project_back.service.impl.*;
import jakarta.validation.Valid;
import java.time.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OperationsController {
  private final OperationsServiceImpl operations;
  private final PayrollServiceImpl payroll;
  private final ShiftExchangeServiceImpl approval;
  private final AttendanceServiceImpl attendance;
  private final Clock clock;
  private final WeeklyRegistrationService weekly;
  private final BonusService bonuses;

  @GetMapping("/notifications")
  Object notifications() {
    return BaseResponse.ok(operations.myNotifications());
  }

  @PatchMapping("/notifications/{id}/read")
  Object read(@PathVariable Long id) {
    operations.readNotification(id);
    return BaseResponse.ok(true);
  }

  @GetMapping("/audit-logs")
  @PreAuthorize("hasRole('ADMIN')")
  Object logs() {
    return BaseResponse.ok(operations.logs());
  }

  @GetMapping("/leaves")
  Object leaves() {
    return BaseResponse.ok(operations.leaves());
  }

  @PostMapping("/leaves")
  Object leave(@Valid @RequestBody Leave d) {
    return BaseResponse.ok(operations.leave(d));
  }

  @PostMapping("/leaves/{id}/approve")
  @PreAuthorize("hasRole('ADMIN')")
  Object approveLeave(@PathVariable Long id, @RequestBody Decision d) {
    operations.approveLeave(id, d.approve());
    return BaseResponse.ok(true);
  }

  @PostMapping("/shift-exchanges/{id}/approve")
  @PreAuthorize("hasRole('ADMIN')")
  Object approve(@PathVariable Long id, @RequestBody Decision d) {
    return BaseResponse.ok(approval.approve(id, d.approve(), false));
  }

  @PostMapping("/shift-exchanges/replacements/{id}/approve")
  @PreAuthorize("hasRole('ADMIN')")
  Object approveReplacement(@PathVariable Long id, @RequestBody Decision d) {
    return BaseResponse.ok(approval.approve(id, d.approve(), true));
  }

  @GetMapping("/shift-registrations/window")
  Object registrationWindow() {
    return BaseResponse.ok(weekly.window());
  }

  @GetMapping("/shift-registrations")
  Object registrations(
      @RequestParam(required = false) LocalDate fromDate,
      @RequestParam(required = false) LocalDate toDate,
      @RequestParam(required = false) Long userId) {
    return BaseResponse.ok(operations.registrations(fromDate, toDate, userId));
  }

  @PostMapping("/shift-registrations")
  Object register(@Valid @RequestBody Register d) {
    return BaseResponse.ok(operations.register(d, false));
  }

  @PostMapping("/shift-registrations/toggle")
  Object toggle(@Valid @RequestBody Register d) {
    return BaseResponse.ok(operations.register(d, true));
  }

  @DeleteMapping("/shift-registrations/{id}")
  Object delete(@PathVariable Long id) {
    operations.removeRegistration(id);
    return BaseResponse.ok(true);
  }

  @PostMapping("/schedules/auto-assign")
  @PreAuthorize("hasRole('ADMIN')")
  Object auto(@Valid @RequestBody Auto d) {
    return BaseResponse.ok(operations.auto(d));
  }

  @PostMapping("/schedules/bulk-apply")
  @PreAuthorize("hasRole('ADMIN')")
  Object bulk(@Valid @RequestBody Bulk d) {
    return BaseResponse.ok(operations.bulk(d));
  }

  @PostMapping("/attendances/{id}/adjustments")
  @PreAuthorize("hasRole('ADMIN')")
  Object correct(@PathVariable Long id, @Valid @RequestBody AdjustTime d) {
    return BaseResponse.ok(operations.correct(id, d));
  }

  @GetMapping("/payroll")
  Object payroll(@RequestParam LocalDate from, @RequestParam LocalDate to) {
    return BaseResponse.ok(payroll.report(from, to));
  }

  @PutMapping("/payroll/adjustment")
  @PreAuthorize("hasRole('ADMIN')")
  Object adjust(@Valid @RequestBody Adjustment d) {
    payroll.adjust(d);
    return BaseResponse.ok(true);
  }

  @GetMapping(value = "/payroll/export", produces = "text/csv;charset=UTF-8")
  org.springframework.http.ResponseEntity<String> export(
      @RequestParam LocalDate from, @RequestParam LocalDate to) {
    return org.springframework.http.ResponseEntity.ok()
        .header("Content-Disposition", "attachment; filename=bang-luong.csv")
        .body(payroll.csv(from, to));
  }

  @GetMapping("/reports/monthly")
  Object monthly(@RequestParam(required = false) LocalDate date) {
    if (date == null) date = LocalDate.now(clock);
    return BaseResponse.ok(
        payroll.report(date.withDayOfMonth(1), date.withDayOfMonth(date.lengthOfMonth())));
  }

  @GetMapping("/reports/daily")
  @PreAuthorize("hasRole('ADMIN')")
  Object daily(@RequestParam LocalDate date) {
    var rows = attendance.getAttendances(date, date, null);
    var hours =
        rows.stream()
            .map(x -> x.getWorkHours())
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    return BaseResponse.ok(
        java.util.Map.of(
            "date",
            date,
            "totalShifts",
            rows.size(),
            "totalHours",
            hours,
            "cashBonusExpense", bonuses.cashExpenses(date),
            "lateCount",
            rows.stream().filter(x -> x.getLateMinutes() > 0).count(),
            "attendances",
            rows));
  }
}
