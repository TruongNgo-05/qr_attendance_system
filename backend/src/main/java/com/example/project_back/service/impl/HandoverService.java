package com.example.project_back.service.impl;

import com.example.project_back.constant.*;
import com.example.project_back.dto.request.HandoverRequests;
import com.example.project_back.dto.response.*;
import com.example.project_back.entity.*;
import com.example.project_back.exception.*;
import com.example.project_back.mapper.*;
import com.example.project_back.repository.*;
import com.example.project_back.service.ShiftRules;
import com.example.project_back.utils.*;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HandoverService {
  private final UserRepository users;
  private final AttendanceRepository attendances;
  private final ShiftAssignmentRepository assignments;
  private final ShiftReplacementRequestRepository requests;
  private final ShiftReplacementMapper mapper;
  private final AttendanceMapper attendanceMapper;
  private final ScheduleServiceImpl schedule;
  private final NotificationService notifications;
  private final QrCodeUtil qr;
  private final Clock clock;
  private final ShopLocationService location;

  AppException bad(String message) { return new AppException(ErrorCode.BAD_REQUEST, message); }
  LocalDateTime now() { return LocalDateTime.now(clock).withNano(0); }

  @Transactional
  public ShiftReplacementResponse create(HandoverRequests.Create d) {
    Long uid = SecurityUtils.getCurrentUserId();
    users.lockById(uid).filter(u -> "EMPLOYEE".equals(u.getRole())).orElseThrow(() -> new AppException(ErrorCode.FORBIDDEN));
    if (uid.equals(d.replacementUserId())) throw bad("Không nhờ chính mình nhận ca.");
    var source = attendances.findTopByUserIdAndStatusOrderByCheckInTimeDesc(uid, AttendanceStatus.CHECKED_IN)
        .orElseThrow(() -> bad("Bạn cần đang chấm công trong ca để nhờ làm tiếp."));
    source = attendances.lockById(source.getId()).orElseThrow();
    var a = source.getShiftAssignment();
    if (a == null || a.getStatus() != ShiftStatus.IN_PROGRESS || !now().isBefore(ShiftRules.end(a)))
      throw bad("Ca không còn phần thời gian để bàn giao.");
    if (requests.existsByHandoverAttendanceIdAndStatusIn(source.getId(),
        List.of(RequestStatus.PENDING_PARTNER, RequestStatus.PENDING_ADMIN, RequestStatus.APPROVED)))
      throw bad("Ca này đã có yêu cầu bàn giao đang xử lý.");
    var target = users.findById(d.replacementUserId())
        .filter(u -> Boolean.TRUE.equals(u.getActive()) && "EMPLOYEE".equals(u.getRole()))
        .orElseThrow(() -> bad("Người nhận phải là nhân viên đang hoạt động."));
    var request = new ShiftReplacementRequest();
    request.setRequester(source.getUser()); request.setReplacementUser(target);
    request.setAssignment(a); request.setReplacementDate(a.getShiftDate());
    request.setStartTime(a.getStartTime()); request.setEndTime(a.getEndTime());
    request.setReason(d.reason()); request.setHandoverAttendanceId(source.getId());
    request.setStatus(RequestStatus.PENDING_PARTNER);
    requests.save(request);
    notifications.notify(target.getId(), "Nhờ làm tiếp ca", source.getUser().getFullName()
        + " nhờ bạn làm phần ca còn lại. Bạn có thể đồng ý hoặc từ chối trực tiếp.", "REPLACEMENT_REQUEST", request.getId());
    return mapper.toResponse(request);
  }

  Attendance liveSource(ShiftReplacementRequest request) {
    if (request.getHandoverAttendanceId() == null) throw bad("Không phải yêu cầu bàn giao giữa ca.");
    var source = attendances.lockById(request.getHandoverAttendanceId()).orElseThrow();
    if (source.getStatus() != AttendanceStatus.CHECKED_IN || source.getShiftAssignment() == null
        || !source.getUser().getId().equals(request.getRequester().getId())
        || !source.getShiftAssignment().getId().equals(request.getAssignment().getId()))
      throw bad("Người nhờ đã ra ca hoặc ca làm đã thay đổi.");
    var a = assignments.lockById(source.getShiftAssignment().getId()).orElseThrow();
    var time = now();
    if (a.getStatus() != ShiftStatus.IN_PROGRESS || !time.isAfter(ShiftRules.start(a))
        || !time.isAfter(source.getCheckInTime().plusSeconds(30)) || !time.isBefore(ShiftRules.end(a)))
      throw bad("Chỉ bàn giao ca đang làm, sau khi vào ca 30 giây và trước giờ kết thúc.");
    return source;
  }

  ShiftAssignment remainder(ShiftReplacementRequest request, ShiftAssignment original, LocalDateTime time) {
    var a = new ShiftAssignment();
    a.setUser(request.getReplacementUser()); a.setAssignedBy(original.getAssignedBy());
    a.setShiftTemplate(original.getShiftTemplate()); a.setShiftDate(time.toLocalDate());
    a.setStartTime(time.toLocalTime()); a.setEndTime(ShiftRules.end(original).toLocalTime());
    a.setHourlyRate(request.getReplacementUser().getHourlyRate()); a.setSalaryMultiplier(original.getSalaryMultiplier());
    a.setStatus(ShiftStatus.IN_PROGRESS); a.setNote("Nhận phần ca còn lại từ yêu cầu #" + request.getId());
    return a;
  }

  // Called inside the recipient response transaction after both employee locks are acquired.
  public void validateReady(ShiftReplacementRequest request) {
    var source = liveSource(request);
    if (attendances.findTopByUserIdAndStatusOrderByCheckInTimeDesc(request.getReplacementUser().getId(), AttendanceStatus.CHECKED_IN).isPresent())
      throw bad("Người nhận đang làm một ca khác.");
    // Acceptance does not punch either employee. Conflict is checked again at the real QR handover.
    var stub = new ShiftAssignment();
    stub.setShiftDate(now().toLocalDate()); stub.setStartTime(now().toLocalTime());
    stub.setEndTime(ShiftRules.end(source.getShiftAssignment()).toLocalTime());
    schedule.available(request.getReplacementUser().getId(), stub, Set.of());
  }

  @Transactional
  public AttendanceResponse finish(Long id, HandoverRequests.Finish proof) {
    location.requireInside(proof.latitude(), proof.longitude(), proof.accuracyMeters());
    String token = proof.qrCode();
    var request = requests.lockById(id).orElseThrow();
    Long uid = SecurityUtils.getCurrentUserId();
    if (!request.getReplacementUser().getId().equals(uid)) throw new AppException(ErrorCode.FORBIDDEN);
    if (!qr.validateQrToken(token)) throw bad("Cần quét mã QR hiện tại tại quán để nhận ca.");
    if (request.getHandoverAttendanceId() == null || request.getStatus() != RequestStatus.APPROVED)
      throw bad("Cần đồng nghiệp đồng ý trước khi nhận ca.");
    if (request.getCompletedAt() != null)
      return attendanceMapper.toResponse(attendances.findById(request.getHandoverResultAttendanceId()).orElseThrow());
    for (Long userId : new TreeSet<Long>(List.of(uid, request.getRequester().getId())))
      users.lockById(userId).filter(u -> Boolean.TRUE.equals(u.getActive())).orElseThrow(() -> bad("Tài khoản đã bị khóa."));
    var source = liveSource(request);
    if (attendances.findTopByUserIdAndStatusOrderByCheckInTimeDesc(uid, AttendanceStatus.CHECKED_IN).isPresent())
      throw bad("Bạn còn ca chưa ra công.");
    var original = source.getShiftAssignment();
    var time = now();
    var next = remainder(request, original, time);
    schedule.available(uid, next, Set.of());
    source.setCheckOutTime(time); source.setStatus(AttendanceStatus.COMPLETED);
    source.setTotalWorkHours(AttendanceServiceImpl.hours(source.getCheckInTime(), time));
    source.setEarlyMinutes(0);
    if (source.getNotes() == null || source.getNotes().isBlank()) source.setNotes("Bàn giao đã đồng ý #" + id);
    original.setEndTime(time.toLocalTime()); original.setStatus(ShiftStatus.COMPLETED);
    assignments.saveAndFlush(next);
    var target = new Attendance();
    target.setUser(request.getReplacementUser()); target.setShiftAssignment(next);
    target.setShiftTemplate(next.getShiftTemplate()); target.setWorkDate(next.getShiftDate());
    target.setCheckInTime(time); target.setStatus(AttendanceStatus.CHECKED_IN);
    target.setHourlyRate(next.getHourlyRate()); target.setSalaryMultiplier(next.getSalaryMultiplier());
    target.setNotes("Nhận bàn giao đã đồng ý #" + id);
    attendances.saveAndFlush(target);
    request.setHandoverAssignmentId(next.getId()); request.setHandoverResultAttendanceId(target.getId());
    request.setCompletedAt(time);
    notifications.notify(request.getRequester().getId(), "Đã bàn giao ca", "Công của bạn được chốt đến " + time.toLocalTime()
        + "; đồng nghiệp bắt đầu nhận phần còn lại.", "REPLACEMENT_REQUEST", id);
    return attendanceMapper.toResponse(target);
  }
}
