package com.example.project_back.service.impl;

import com.example.project_back.constant.*;
import com.example.project_back.dto.request.*;
import com.example.project_back.dto.response.*;
import com.example.project_back.entity.*;
import com.example.project_back.exception.*;
import com.example.project_back.mapper.*;
import com.example.project_back.repository.*;
import com.example.project_back.service.*;
import com.example.project_back.utils.SecurityUtils;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ShiftExchangeServiceImpl implements ShiftExchangeService {
  private final ShiftExchangeRequestRepository exchanges;
  private final ShiftReplacementRequestRepository replacements;
  private final ShiftAssignmentRepository assignments;
  private final UserRepository users;
  private final ShiftExchangeMapper exchangeMapper;
  private final ShiftReplacementMapper replacementMapper;
  private final ScheduleServiceImpl schedule;
  private final Clock clock;
  private final HandoverService handovers;
  private final NotificationService notifications;

  AppException bad(String m) {
    return new AppException(ErrorCode.BAD_REQUEST, m);
  }

  ShiftAssignment assignment(Long id) {
    return assignments.findById(id).orElseThrow(() -> bad("Không tìm thấy ca."));
  }

  @Transactional
  public ShiftExchangeResponse createExchangeRequest(CreateShiftExchangeRequest d) {
    Long uid = SecurityUtils.getCurrentUserId();
    var a = assignment(d.getRequesterShiftId());
    var z = assignment(d.getTargetShiftId());
    if (uid.equals(d.getTargetUserId())
        || !a.getUser().getId().equals(uid)
        || !z.getUser().getId().equals(d.getTargetUserId()))
      throw bad("Nhân viên hoặc chủ ca không hợp lệ.");
    schedule.mutable(a);
    schedule.mutable(z);
    var x = new ShiftExchangeRequest();
    x.setRequester(a.getUser());
    x.setRequesterAssignment(a);
    x.setTargetEmployee(z.getUser());
    x.setTargetAssignment(z);
    x.setStatus(RequestStatus.PENDING_PARTNER);
    x.setRequesterReason(d.getReason());
    exchanges.save(x);
    notifications.notify(
        z.getUser().getId(),
        "Yêu cầu đổi ca",
        a.getUser().getFullName() + " muốn đổi ca với bạn.",
        "EXCHANGE_REQUEST",
        x.getId());
    return exchangeMapper.toResponse(x);
  }

  void lockParticipants(Long first, Long second) {
    for (Long id : new TreeSet<Long>(List.of(first, second)))
      users.lockById(id).filter(u -> Boolean.TRUE.equals(u.getActive()) && "EMPLOYEE".equals(u.getRole()))
          .orElseThrow(() -> bad("Nhân viên đã bị khóa."));
  }

  @Transactional
  public ShiftExchangeResponse respondToExchangeRequest(Long id, PartnerDecisionRequest d) {
    var x = exchanges.lockById(id).orElseThrow();
    if (!x.getTargetEmployee().getId().equals(SecurityUtils.getCurrentUserId())
        || x.getStatus() != RequestStatus.PENDING_PARTNER)
      throw bad("Chỉ người nhận được phản hồi, mỗi yêu cầu xử lý một lần.");
    boolean yes = Boolean.TRUE.equals(d.getAccept());
    if (yes) {
      lockParticipants(x.getRequester().getId(), x.getTargetEmployee().getId());
      for (Long aid : new TreeSet<Long>(List.of(x.getRequesterAssignment().getId(), x.getTargetAssignment().getId())))
        assignments.lockById(aid).orElseThrow();
      var a = x.getRequesterAssignment(); var z = x.getTargetAssignment();
      if (!a.getUser().getId().equals(x.getRequester().getId())
          || !z.getUser().getId().equals(x.getTargetEmployee().getId())) throw bad("Chủ ca đã thay đổi.");
      schedule.mutable(a); schedule.mutable(z);
      var ignore = Set.of(a.getId(), z.getId());
      schedule.available(x.getTargetEmployee().getId(), a, ignore);
      schedule.available(x.getRequester().getId(), z, ignore);
      a.setUser(x.getTargetEmployee()); a.setHourlyRate(x.getTargetEmployee().getHourlyRate());
      z.setUser(x.getRequester()); z.setHourlyRate(x.getRequester().getHourlyRate());
    }
    x.setStatus(yes ? RequestStatus.APPROVED : RequestStatus.REJECTED_PARTNER);
    x.setPartnerResponseNote(d.getResponseNote()); x.setRespondedAt(LocalDateTime.now(clock));
    notifications.notify(x.getRequester().getId(), "Phản hồi đổi ca",
        yes ? "Đồng nghiệp đã đồng ý. Hai ca đã được đổi lịch." : "Đồng nghiệp đã từ chối.", "EXCHANGE_REQUEST", id);
    return exchangeMapper.toResponse(x);
  }

  @Transactional
  public ShiftReplacementResponse createReplacementRequest(CreateShiftReplacementRequest d) {
    Long uid = SecurityUtils.getCurrentUserId();
    var a = assignment(d.getShiftAssignmentId());
    if (uid.equals(d.getReplacementUserId()) || !a.getUser().getId().equals(uid))
      throw bad("Ca/người nhận không hợp lệ.");
    schedule.mutable(a);
    if (d.getStartTime() != null
        && (!d.getStartTime().equals(a.getStartTime())
            || !java.util.Objects.equals(d.getEndTime(), a.getEndTime())))
      throw bad("Nhận thay toàn ca: giờ cần trùng ca đã phân.");
    var target =
        users
            .findById(d.getReplacementUserId())
            .filter(u -> Boolean.TRUE.equals(u.getActive()) && "EMPLOYEE".equals(u.getRole()))
            .orElseThrow(() -> bad("Người nhận không hoạt động."));
    var x = new ShiftReplacementRequest();
    x.setRequester(a.getUser());
    x.setAssignment(a);
    x.setReplacementUser(target);
    x.setReplacementDate(a.getShiftDate());
    x.setStartTime(a.getStartTime());
    x.setEndTime(a.getEndTime());
    x.setReason(d.getReason());
    x.setStatus(RequestStatus.PENDING_PARTNER);
    replacements.save(x);
    notifications.notify(
        target.getId(),
        "Nhờ làm thay",
        a.getUser().getFullName() + " nhờ bạn nhận ca.",
        "REPLACEMENT_REQUEST",
        x.getId());
    return replacementMapper.toResponse(x);
  }

  @Transactional
  public ShiftReplacementResponse respondToReplacementRequest(Long id, PartnerDecisionRequest d) {
    var x = replacements.lockById(id).orElseThrow();
    if (!x.getReplacementUser().getId().equals(SecurityUtils.getCurrentUserId())
        || x.getStatus() != RequestStatus.PENDING_PARTNER)
      throw bad("Chỉ người nhận được phản hồi, mỗi yêu cầu xử lý một lần.");
    boolean yes = Boolean.TRUE.equals(d.getAccept());
    if (yes) {
      lockParticipants(x.getRequester().getId(), x.getReplacementUser().getId());
      if (x.getHandoverAttendanceId() != null) {
        handovers.validateReady(x);
      } else {
        var a = assignments.lockById(x.getAssignment().getId()).orElseThrow();
        if (!a.getUser().getId().equals(x.getRequester().getId())) throw bad("Chủ ca đã thay đổi.");
        schedule.mutable(a);
        schedule.available(x.getReplacementUser().getId(), a, Set.of(a.getId()));
        a.setUser(x.getReplacementUser()); a.setHourlyRate(x.getReplacementUser().getHourlyRate());
      }
    }
    x.setStatus(yes ? RequestStatus.APPROVED : RequestStatus.REJECTED_PARTNER);
    x.setPartnerResponseNote(d.getResponseNote()); x.setRespondedAt(LocalDateTime.now(clock));
    notifications.notify(x.getRequester().getId(), "Phản hồi làm thay",
        yes ? (x.getHandoverAttendanceId() != null ? "Đã đồng ý. Chờ đồng nghiệp quét QR để nhận phần ca còn lại."
          : "Đồng nghiệp đã nhận ca; lịch đã cập nhật.") : "Đồng nghiệp đã từ chối.", "REPLACEMENT_REQUEST", id);
    if (yes && x.getHandoverAttendanceId() != null)
      notifications.notify(x.getReplacementUser().getId(), "Sẵn sàng nhận bàn giao",
          "Quét QR tại quán để bắt đầu nhận ca. Giờ công chỉ chuyển khi xác nhận QR.", "REPLACEMENT_REQUEST", id);
    return replacementMapper.toResponse(x);
  }

  // Kept only to reject obsolete clients: an admin cannot accept on behalf of a coworker.
  public Object approve(Long id, boolean yes, boolean replacement) {
    throw new AppException(ErrorCode.FORBIDDEN, "Yêu cầu do đồng nghiệp phản hồi, không qua admin.");
  }

  @Transactional(readOnly = true)
  public List<ShiftExchangeResponse> getMyExchangeRequests() {
    Long uid = SecurityUtils.getCurrentUserId();
    return exchanges.findByRequesterIdOrTargetEmployeeIdOrderByCreatedAtDesc(uid, uid).stream()
        .map(exchangeMapper::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<ShiftReplacementResponse> getMyReplacementRequests() {
    Long uid = SecurityUtils.getCurrentUserId();
    return replacements.findByRequesterIdOrReplacementUserIdOrderByCreatedAtDesc(uid, uid).stream()
        .map(replacementMapper::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<ShiftExchangeResponse> getAllExchangeRequests() {
    return exchanges.findAll().stream().map(exchangeMapper::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public List<ShiftReplacementResponse> getAllReplacementRequests() {
    return replacements.findAll().stream().map(replacementMapper::toResponse).toList();
  }
}
