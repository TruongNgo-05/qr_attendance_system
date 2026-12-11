package com.example.project_back.service.impl;

import com.example.project_back.constant.ShiftStatus;
import com.example.project_back.dto.request.*;
import com.example.project_back.dto.response.*;
import com.example.project_back.entity.*;
import com.example.project_back.exception.*;
import com.example.project_back.mapper.ShiftAssignmentMapper;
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
public class ScheduleServiceImpl implements ScheduleService {
  private final ShiftAssignmentRepository repo;
  private final ShiftTemplateRepository templates;
  private final UserRepository users;
  private final ShiftAssignmentMapper mapper;
  private final Clock clock;

  public void available(Long uid, ShiftAssignment target, Set<Long> ignore) {
    for (var a :
        repo.findByUserIdAndShiftDateBetween(
            uid, target.getShiftDate().minusDays(1), target.getShiftDate().plusDays(1)))
      if (a.getStatus() != ShiftStatus.CANCELLED
          && !ignore.contains(a.getId())
          && ShiftRules.overlap(a, target))
        throw new AppException(
            ErrorCode.SHIFT_ALREADY_ASSIGNED, "Nhân viên có ca trùng giờ, kể cả ca qua đêm.");
  }

  public void mutable(ShiftAssignment a) {
    if (a.getStatus() != ShiftStatus.SCHEDULED
        || !ShiftRules.start(a).isAfter(LocalDateTime.now(clock)))
      throw new AppException(ErrorCode.BAD_REQUEST, "Chỉ thay đổi ca chưa bắt đầu/chưa chấm công.");
  }

  @Transactional(readOnly = true)
  public List<ShiftAssignmentResponse> getAssignments(LocalDate from, LocalDate to, Long uid) {
    if (from == null) from = LocalDate.now(clock).minusDays(7);
    if (to == null) to = LocalDate.now(clock).plusDays(14);
    if (from.isAfter(to) || from.plusDays(62).isBefore(to))
      throw new AppException(ErrorCode.BAD_REQUEST, "Chọn tối đa 62 ngày.");
    var rows =
        uid == null
            ? repo.findByShiftDateBetween(from, to)
            : repo.findByUserIdAndShiftDateBetween(uid, from, to);
    var out = new ArrayList<ShiftAssignmentResponse>();
    for (var a : rows) if (a.getStatus() != ShiftStatus.CANCELLED) out.add(mapper.toResponse(a));
    return out;
  }

  @Transactional
  public ShiftAssignmentResponse assignShift(AssignShiftRequest d) {
    var u =
        users
            .lockById(d.getUserId())
            .filter(x -> Boolean.TRUE.equals(x.getActive()) && "EMPLOYEE".equals(x.getRole()))
            .orElseThrow(
                () -> new AppException(ErrorCode.BAD_REQUEST, "Nhân viên không hoạt động."));
    var t =
        templates
            .findById(d.getShiftTemplateId())
            .filter(x -> Boolean.TRUE.equals(x.getIsActive()))
            .orElseThrow(() -> new AppException(ErrorCode.BAD_REQUEST, "Ca đã tắt."));
    var a = new ShiftAssignment();
    a.setUser(u);
    a.setShiftTemplate(t);
    a.setShiftDate(d.getWorkDate());
    a.setStartTime(t.getStartTime());
    a.setEndTime(t.getEndTime());
    a.setHourlyRate(u.getHourlyRate());
    a.setSalaryMultiplier(t.getSalaryMultiplier());
    a.setStatus(ShiftStatus.SCHEDULED);
    a.setAssignedBy(users.findById(SecurityUtils.getCurrentUserId()).orElseThrow());
    a.setNote(d.getNote());
    mutable(a);
    available(u.getId(), a, Set.of());
    return mapper.toResponse(repo.save(a));
  }

  @Transactional
  public List<ShiftAssignmentResponse> bulkAssign(BulkAssignShiftRequest d) {
    var out = new ArrayList<ShiftAssignmentResponse>();
    for (var x : d.getAssignments()) out.add(assignShift(x));
    return out;
  }

  @Transactional
  public void deleteAssignment(Long id) {
    var a = repo.lockById(id).orElseThrow();
    mutable(a);
    a.setStatus(ShiftStatus.CANCELLED);
  }

  @Transactional(readOnly = true)
  public List<StaffShiftCountResponse> getWeeklyStaffShiftCounts(LocalDate d) {
    if (d == null) d = LocalDate.now(clock);
    var start = d.minusDays(d.getDayOfWeek().getValue() - 1);
    var all = repo.findByShiftDateBetween(start, start.plusDays(6));
    var out = new ArrayList<StaffShiftCountResponse>();
    for (var u : users.findByIsActiveTrue()) {
      long count =
          all.stream()
              .filter(
                  a ->
                      a.getUser().getId().equals(u.getId())
                          && a.getStatus() != ShiftStatus.CANCELLED)
              .count();
      out.add(
          StaffShiftCountResponse.builder()
              .userId(u.getId())
              .userName(u.getFullName())
              .userPhone(u.getPhone())
              .userAvatar(u.getAvatarUrl())
              .shiftCount(count)
              .build());
    }
    return out;
  }
}
