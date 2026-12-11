package com.example.project_back.service.impl;

import com.example.project_back.exception.AppException;
import com.example.project_back.exception.ErrorCode;
import com.example.project_back.repository.ShiftRegistrationRepository;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WeeklyRegistrationService {
  private final ShiftRegistrationRepository registrations;
  private final Clock clock;

  public static LocalDate monday(LocalDate day) {
    return day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
  }
  public LocalDate currentWeekStart() { return monday(LocalDate.now(clock)); }
  public LocalDate nextWeekStart() { return currentWeekStart().plusWeeks(1); }
  public Map<String, Object> window() {
    return Map.of("weekStart", nextWeekStart(), "weekEnd", nextWeekStart().plusDays(6),
      "serverToday", LocalDate.now(clock), "closesAt", nextWeekStart().atStartOfDay(),
      "timezone", clock.getZone().getId());
  }
  public void requireNextWeek(LocalDate day) {
    if (day == null || day.isBefore(nextWeekStart()) || day.isAfter(nextWeekStart().plusDays(6)))
      throw new AppException(ErrorCode.BAD_REQUEST, "Chỉ đăng ký hoặc hủy ca của tuần sau (Thứ Hai đến Chủ Nhật).");
  }
  @Transactional
  @Scheduled(cron = "0 0 0 * * MON", zone = "Asia/Ho_Chi_Minh")
  @EventListener(ApplicationReadyEvent.class)
  public void cleanupExpired() {
    // Only preferences are removed. Assigned shifts and attendance/payroll history are preserved.
    registrations.deleteExpiredBefore(currentWeekStart());
  }
}
