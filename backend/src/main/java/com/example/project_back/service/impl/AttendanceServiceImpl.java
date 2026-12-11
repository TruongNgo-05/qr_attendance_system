package com.example.project_back.service.impl;

import com.example.project_back.constant.*;
import com.example.project_back.dto.request.*;
import com.example.project_back.dto.response.*;
import com.example.project_back.entity.*;
import com.example.project_back.exception.*;
import com.example.project_back.mapper.AttendanceMapper;
import com.example.project_back.repository.*;
import com.example.project_back.service.*;
import com.example.project_back.utils.*;
import java.math.*;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {
  private final AttendanceRepository repo;
  private final ShiftAssignmentRepository assignments;
  private final UserRepository users;
  private final ShopSettingRepository settings;
  private final AttendanceMapper mapper;
  private final QrCodeUtil qr;
  private final Clock clock;
  private final ShopLocationService location;

  void requireEmployee() {
    users.findById(SecurityUtils.getCurrentUserId()).filter(u -> "EMPLOYEE".equals(u.getRole()))
      .orElseThrow(() -> new AppException(ErrorCode.FORBIDDEN,"Chủ quán chỉ quản trị, không chấm công nhân viên."));
  }
  int value(String key, int fallback) {
    try {
      return settings
          .findBySettingKey(key)
          .map(x -> Integer.parseInt(x.getSettingValue()))
          .orElse(fallback);
    } catch (Exception e) {
      return fallback;
    }
  }

  AppException bad(String m) {
    return new AppException(ErrorCode.BAD_REQUEST, m);
  }

  public AttendanceQrCodeResponse generateCurrentQrCode() {
    var now = LocalDateTime.now(clock);
    String token = qr.generateQrToken();
    return AttendanceQrCodeResponse.builder()
        .qrCodeToken(token)
        .qrCodeData(token)
        .generatedAt(now)
        .expiresAt(null)
        .refreshIntervalSeconds(0)
        .build();
  }

  @Transactional
  public AttendanceResponse checkIn(CheckInRequest d) {
    requireEmployee();
    location.requireInside(d.getLatitude(), d.getLongitude(), d.getAccuracyMeters());
    if (!qr.validateQrToken(d.getQrCode())) throw bad("QR không hợp lệ hoặc đã được admin thay mới.");
    Long uid = SecurityUtils.getCurrentUserId();
    var u = users.lockById(uid).orElseThrow();
    if (repo.findTopByUserIdAndStatusOrderByCheckInTimeDesc(uid, AttendanceStatus.CHECKED_IN)
        .isPresent()) throw bad("Bạn còn ca chưa ra công.");
    var now = LocalDateTime.now(clock);
    ShiftAssignment a;
    if (d.getShiftAssignmentId() != null)
      a = assignments.lockById(d.getShiftAssignmentId()).orElseThrow();
    else
      a =
          assignments
              .findByUserIdAndShiftDateBetween(
                  uid, now.toLocalDate().minusDays(1), now.toLocalDate())
              .stream()
              .filter(
                  x ->
                      x.getStatus() == ShiftStatus.SCHEDULED
                          && !now.isBefore(
                              ShiftRules.start(x).minusMinutes(value("early_check_in_minutes", 30)))
                          && now.isBefore(ShiftRules.end(x)))
              .findFirst()
              .orElseThrow(() -> bad("Không có ca phù hợp."));
    if (!a.getUser().getId().equals(uid) || a.getStatus() != ShiftStatus.SCHEDULED)
      throw bad("Ca không thuộc về bạn hoặc đã chấm công.");
    if (now.isBefore(ShiftRules.start(a).minusMinutes(value("early_check_in_minutes", 30)))
        || !now.isBefore(ShiftRules.end(a))) throw bad("Ngoài giờ vào ca.");
    var x = new Attendance();
    x.setUser(u);
    x.setShiftAssignment(a);
    x.setShiftTemplate(a.getShiftTemplate());
    x.setWorkDate(a.getShiftDate());
    x.setCheckInTime(now);
    x.setStatus(AttendanceStatus.CHECKED_IN);
    long late = Duration.between(ShiftRules.start(a), now).toMinutes();
    x.setLateMinutes(late > value("grace_period_late_minutes", 5) ? (int) late : 0);
    x.setEarlyMinutes(0);
    x.setTotalWorkHours(BigDecimal.ZERO);
    x.setOvertimeHours(BigDecimal.ZERO);
    x.setIsAdjusted(false);
    x.setHourlyRate(a.getHourlyRate() != null ? a.getHourlyRate() : u.getHourlyRate());
    x.setSalaryMultiplier(
        a.getSalaryMultiplier() != null ? a.getSalaryMultiplier() : BigDecimal.ONE);
    x.setNotes(d.getNote());
    a.setStatus(ShiftStatus.IN_PROGRESS);
    return mapper.toResponse(repo.save(x));
  }

  @Transactional
  public AttendanceResponse checkOut(CheckOutRequest d) {
    requireEmployee();
    location.requireInside(d.getLatitude(), d.getLongitude(), d.getAccuracyMeters());
    Long uid = SecurityUtils.getCurrentUserId();
    users.lockById(uid).orElseThrow();
    var x = repo.lockById(d.getAttendanceId()).orElseThrow();
    if (!x.getUser().getId().equals(uid)) throw new AppException(ErrorCode.FORBIDDEN);
    if (!qr.validateQrToken(d.getQrCode())) throw bad("Quét mã QR hiện tại của quán để ra ca.");
    if (x.getStatus() != AttendanceStatus.CHECKED_IN) throw bad("Ca đã kết thúc.");
    var now = LocalDateTime.now(clock);
    if (!now.isAfter(x.getCheckInTime().plusSeconds(30)))
      throw bad("Ra ca cần cách vào ca ít nhất 30 giây.");
    var a = x.getShiftAssignment();
    if (a == null || now.isAfter(ShiftRules.end(a).plusHours(2)))
      throw bad("Quá giờ ra ca hoặc ca cũ thiếu phân công. Liên hệ admin chỉnh công.");
    x.setCheckOutTime(now);
    x.setStatus(AttendanceStatus.COMPLETED);
    long early = Duration.between(now, ShiftRules.end(a)).toMinutes();
    x.setEarlyMinutes(early > value("grace_period_early_minutes", 0) ? (int) early : 0);
    x.setTotalWorkHours(hours(x.getCheckInTime(), now));
    a.setStatus(ShiftStatus.COMPLETED);
    return mapper.toResponse(x);
  }

  public static BigDecimal hours(LocalDateTime in, LocalDateTime out) {
    return BigDecimal.valueOf(Duration.between(in, out).getSeconds())
        .divide(BigDecimal.valueOf(3600), 4, RoundingMode.HALF_UP);
  }

  @Transactional(readOnly = true)
  public List<AttendanceResponse> getAttendances(LocalDate from, LocalDate to, Long uid) {
    if (!SecurityUtils.isManagement()) uid = SecurityUtils.getCurrentUserId();
    if (from == null) from = LocalDate.now(clock).minusDays(31);
    if (to == null) to = LocalDate.now(clock);
    if (from.isAfter(to) || from.plusYears(1).isBefore(to))
      throw bad("Khoảng thời gian tối đa 1 năm.");
    var out = new ArrayList<AttendanceResponse>();
    for (var x : repo.findAll())
      if ((uid == null || uid.equals(x.getUser().getId()))
          && !x.getWorkDate().isBefore(from)
          && !x.getWorkDate().isAfter(to)) out.add(mapper.toResponse(x));
    return out;
  }

  @Transactional(readOnly = true)
  public AttendanceResponse getActiveAttendance(Long uid) {
    if (!SecurityUtils.isManagement() || uid == null) uid = SecurityUtils.getCurrentUserId();
    return repo.findTopByUserIdAndStatusOrderByCheckInTimeDesc(uid, AttendanceStatus.CHECKED_IN)
        .map(mapper::toResponse)
        .orElse(null);
  }
}
