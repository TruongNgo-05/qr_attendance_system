package com.example.project_back.service.impl;

import com.example.project_back.constant.*;
import com.example.project_back.dto.request.*;
import com.example.project_back.dto.request.OperationsRequests.*;
import com.example.project_back.entity.*;
import com.example.project_back.exception.*;
import com.example.project_back.mapper.AttendanceMapper;
import com.example.project_back.repository.*;
import com.example.project_back.service.ShiftRules;
import com.example.project_back.utils.SecurityUtils;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OperationsServiceImpl {
  private final UserRepository users;
  private final ShiftTemplateRepository templates;
  private final ShiftAssignmentRepository assignments;
  private final ShiftRegistrationRepository registrations;
  private final LeaveRequestRepository leaves;
  private final NotificationRepository notifications;
  private final AuditLogRepository audits;
  private final AttendanceRepository attendances;
  private final AttendanceAdjustmentRepository corrections;
  private final AttendanceMapper mapper;
  private final ScheduleServiceImpl schedule;
  private final NotificationService notification;
  private final Clock clock;
  private final WeeklyRegistrationService weekly;

  AppException bad(String m) {
    return new AppException(ErrorCode.BAD_REQUEST, m);
  }

  Long uid() {
    return SecurityUtils.getCurrentUserId();
  }

  @Transactional(readOnly = true)
  public Object myNotifications() {
    return notifications.findByUserIdOrderByCreatedAtDesc(uid());
  }

  @Transactional
  public void readNotification(Long id) {
    var n = notifications.findById(id).orElseThrow();
    if (!n.getUserId().equals(uid())) throw new AppException(ErrorCode.FORBIDDEN);
    n.setRead(true);
  }

  @Transactional(readOnly = true)
  public Object logs() {
    return audits.findAll();
  }

  public void audit(String action, String entity, Long id) {
    var x = new AuditLog();
    x.setUserId(uid());
    x.setAction(action);
    x.setEntityName(entity);
    x.setEntityId(id);
    x.setCreatedAt(LocalDateTime.now(clock));
    audits.save(x);
  }

  @Transactional
  public Object leave(Leave d) {
    var a = assignments.lockById(d.assignmentId()).orElseThrow();
    if (!a.getUser().getId().equals(uid())) throw new AppException(ErrorCode.FORBIDDEN);
    schedule.mutable(a);
    var x = new LeaveRequest();
    x.setUserId(uid());
    x.setAssignmentId(a.getId());
    x.setReason(d.reason());
    x.setCreatedAt(LocalDateTime.now(clock));
    return leaves.save(x);
  }

  @Transactional(readOnly = true)
  public Object leaves() {
    return leaves.findAll().stream()
        .filter(x -> SecurityUtils.isManagement() || x.getUserId().equals(uid()))
        .toList();
  }

  @Transactional
  public void approveLeave(Long id, boolean yes) {
    var x = leaves.lockById(id).orElseThrow();
    if (x.getUserId().equals(uid()) || !x.getStatus().equals("PENDING"))
      throw bad("Không tự duyệt hoặc duyệt lại đơn.");
    if (yes) {
      var a = assignments.lockById(x.getAssignmentId()).orElseThrow();
      if (!a.getUser().getId().equals(x.getUserId())) throw bad("Chủ ca đã đổi.");
      schedule.mutable(a);
      a.setStatus(ShiftStatus.CANCELLED);
    }
    x.setStatus(yes ? "APPROVED" : "REJECTED");
    x.setReviewedBy(uid());
    notification.notify(
        x.getUserId(),
        "Đơn nghỉ",
        yes ? "Đã duyệt. Lịch đã cập nhật." : "Admin từ chối.",
        "SYSTEM",
        id);
    audit("REVIEW_LEAVE", "LeaveRequest", id);
  }

  @Transactional
  public List<Map<String, Object>> registrations(LocalDate from, LocalDate to, Long userId) {
    weekly.cleanupExpired();
    if (!SecurityUtils.isManagement()) {
      userId = uid();
      from = weekly.nextWeekStart();
      to = from.plusDays(6);
    }
    if (from == null) from = weekly.currentWeekStart();
    if (to == null) to = from.plusDays(28);
    if (from.isAfter(to) || from.plusDays(62).isBefore(to)) throw bad("Chọn tối đa 62 ngày.");
    var out = new ArrayList<Map<String, Object>>();
    for (var x : registrations.findAll()) {
      if (userId != null && !userId.equals(x.getUserId())
          || x.getShiftDate().isBefore(from)
          || x.getShiftDate().isAfter(to)) continue;
      var u = users.findById(x.getUserId()).orElseThrow();
      var t = templates.findById(x.getShiftTemplateId()).orElseThrow();
      var m = new LinkedHashMap<String, Object>();
      m.put("id", x.getId());
      m.put("userId", u.getId());
      m.put("shiftTemplateId", t.getId());
      m.put("shiftDate", x.getShiftDate());
      m.put("note", x.getNote());
      m.put("userName", u.getFullName());
      m.put("userPhone", u.getPhone());
      m.put("shiftName", t.getName());
      m.put("startTime", t.getStartTime());
      m.put("plannedEndTime", t.getEndTime());
      out.add(m);
    }
    return out;
  }

  @Transactional
  public Object register(Register d, boolean toggle) {
    weekly.requireNextWeek(d.shiftDate());
    weekly.cleanupExpired();
    Long userId = SecurityUtils.isManagement() && d.userId() != null ? d.userId() : uid();
    users.lockById(userId).orElseThrow();
    var t = templates.findById(d.shiftTemplateId()).orElseThrow();
    if (!Boolean.TRUE.equals(t.getIsActive())
        || !d.shiftDate().atTime(t.getStartTime()).isAfter(LocalDateTime.now(clock)))
      throw bad("Chỉ đăng ký ca tương lai đang hoạt động.");
    var old =
        registrations.findAll().stream()
            .filter(
                x ->
                    x.getUserId().equals(userId)
                        && x.getShiftDate().equals(d.shiftDate())
                        && x.getShiftTemplateId().equals(t.getId()))
            .findFirst();
    if (old.isPresent()) {
      if (!toggle) throw bad("Đã đăng ký ca này.");
      registrations.delete(old.get());
      return Map.of("action", "REMOVED");
    }
    var x = new ShiftRegistration();
    x.setUserId(userId);
    x.setShiftTemplateId(t.getId());
    x.setShiftDate(d.shiftDate());
    x.setNote(d.note());
    x.setCreatedAt(LocalDateTime.now(clock));
    registrations.save(x);
    return Map.of("action", "ADDED", "id", x.getId());
  }

  @Transactional
  public void removeRegistration(Long id) {
    var x = registrations.findById(id).orElseThrow();
    if (!SecurityUtils.isManagement() && !x.getUserId().equals(uid()))
      throw new AppException(ErrorCode.FORBIDDEN);
    weekly.requireNextWeek(x.getShiftDate());
    registrations.delete(x);
  }

  void reset(List<LocalDate> dates) {
    for (var x : assignments.findAll())
      if (dates.contains(x.getShiftDate())
          && x.getStatus() == ShiftStatus.SCHEDULED
          && ShiftRules.start(x).isAfter(LocalDateTime.now(clock)))
        x.setStatus(ShiftStatus.CANCELLED);
  }

  @Transactional
  public Object bulk(Bulk d) {
    if (d.clearExisting()) reset(d.weekDates());
    int count = 0;
    for (var x : d.schedulesToSave()) {
      if (x.userId() == null || !d.weekDates().contains(x.shiftDate()))
        throw bad("Dòng import thiếu nhân viên/sai tuần.");
      schedule.assignShift(
          AssignShiftRequest.builder()
              .userId(x.userId())
              .shiftTemplateId(x.shiftTemplateId())
              .workDate(x.shiftDate())
              .note(x.note())
              .build());
      count++;
    }
    audit("BULK_SCHEDULE", "ShiftAssignment", null);
    return Map.of("totalAssigned", count);
  }

  @Transactional
  public Object auto(Auto d) {
    if (d.weekDates()==null || d.weekDates().isEmpty() || d.weekDates().size()>7
        || d.weekDates().stream().anyMatch(Objects::isNull) || new HashSet<>(d.weekDates()).size()!=d.weekDates().size()) throw bad("Chọn ngày trong một tuần, không được trùng.");
    var week = WeeklyRegistrationService.monday(d.weekDates().get(0));
    if (d.weekDates().stream().anyMatch(date -> !WeeklyRegistrationService.monday(date).equals(week)))
      throw bad("Chỉ xếp ca trong cùng một tuần.");
    var staff = new ArrayList<>(users.findByRoleAndIsActiveTrue("EMPLOYEE"));
    if (d.employeeIds()!=null) {
      if (d.employeeIds().isEmpty() || d.employeeIds().stream().anyMatch(Objects::isNull)) throw bad("Chọn ít nhất một nhân viên.");
      var ids = new HashSet<>(d.employeeIds());
      staff.removeIf(u -> !ids.contains(u.getId()));
      if (staff.size()!=ids.size()) throw bad("Có tài khoản đã khóa/xóa hoặc không phải nhân viên.");
    }
    if (staff.isEmpty()) throw bad("Không có nhân viên phù hợp.");
    staff.sort(Comparator.comparing(User::getId));
    for (var u:staff) users.lockById(u.getId()).orElseThrow();
    var selected = staff.stream().map(User::getId).collect(java.util.stream.Collectors.toSet());
    if (d.resetExisting()) for (var a:assignments.findAll())
      if (selected.contains(a.getUser().getId()) && d.weekDates().contains(a.getShiftDate())
          && a.getStatus()==ShiftStatus.SCHEDULED && ShiftRules.start(a).isAfter(LocalDateTime.now(clock))) a.setStatus(ShiftStatus.CANCELLED);
    var counts = new HashMap<Long,Long>(); var minutes = new HashMap<Long,Long>();
    for (var u:staff) { counts.put(u.getId(),0L); minutes.put(u.getId(),0L); }
    for (var a:assignments.findAll()) if (selected.contains(a.getUser().getId()) && d.weekDates().contains(a.getShiftDate()) && a.getStatus()!=ShiftStatus.CANCELLED) {
      counts.merge(a.getUser().getId(),1L,Long::sum);
      minutes.merge(a.getUser().getId(),Duration.between(ShiftRules.start(a),ShiftRules.end(a)).toMinutes(),Long::sum);
    }
    var regs = registrations.findAll();
    boolean strict = !Boolean.FALSE.equals(d.registeredOnly());
    record Slot(LocalDate date, ShiftTemplate template, int options) {}
    var slots = new ArrayList<Slot>();
    for (var date:new TreeSet<>(d.weekDates())) for (var t:templates.findByIsActiveTrueOrderByStartTimeAsc()) {
      if (!date.atTime(t.getStartTime()).isAfter(LocalDateTime.now(clock))) continue;
      int options=(int)staff.stream().filter(u -> !strict || regs.stream().anyMatch(g -> g.getUserId().equals(u.getId()) && g.getShiftDate().equals(date) && g.getShiftTemplateId().equals(t.getId()))).count();
      slots.add(new Slot(date,t,options));
    }
    // Fill the hardest slots first; among available staff choose the least-loaded,
    // and randomize only exact ties so randomness cannot override fairness.
    slots.sort(Comparator.comparingInt(Slot::options).thenComparing(Slot::date).thenComparing(x -> x.template().getStartTime()));
    int assigned=0; var shortfalls=new ArrayList<String>();
    for (var slot:slots) {
      var date=slot.date(); var t=slot.template();
      long existing=assignments.findByShiftDateBetween(date,date).stream().filter(a -> a.getShiftTemplate().getId().equals(t.getId()) && a.getStatus()!=ShiftStatus.CANCELLED).count();
      int need=t.getDefaultEmployeesRequired()-(int)existing;
      var candidates=new ArrayList<>(staff);
      candidates.removeIf(u -> strict && regs.stream().noneMatch(g -> g.getUserId().equals(u.getId()) && g.getShiftDate().equals(date) && g.getShiftTemplateId().equals(t.getId())));
      Collections.shuffle(candidates);
      candidates.sort(Comparator.<User>comparingLong(u -> counts.get(u.getId())).thenComparingLong(u -> minutes.get(u.getId())));
      for (var u:candidates) {
        if (need<=0) break;
        var target=new ShiftAssignment();target.setShiftDate(date);target.setShiftTemplate(t);target.setStartTime(t.getStartTime());target.setEndTime(t.getEndTime());
        try {schedule.available(u.getId(),target,Set.of());} catch (AppException conflict) {continue;}
        schedule.assignShift(AssignShiftRequest.builder().userId(u.getId()).shiftTemplateId(t.getId()).workDate(date).note("Xếp ngẫu nhiên cân bằng trong nhóm đã chọn").build());
        counts.merge(u.getId(),1L,Long::sum);minutes.merge(u.getId(),Duration.between(ShiftRules.start(target),ShiftRules.end(target)).toMinutes(),Long::sum);
        assigned++;need--;
      }
      if (need>0) shortfalls.add(date+" "+t.getName()+": thiếu "+need);
    }
    var hours=new LinkedHashMap<Long,Double>();for(var u:staff)hours.put(u.getId(),minutes.get(u.getId())/60.0);
    audit("RANDOM_BALANCED_SCHEDULE","ShiftAssignment",null);
    return Map.of("totalAssigned",assigned,"employeeCounts",counts,"employeeHours",hours,"shortfalls",shortfalls);
  }

  @Transactional
  public Object correct(Long id, AdjustTime d) {
    var x = attendances.lockById(id).orElseThrow();
    if (!d.newCheckOut().isAfter(d.newCheckIn())
        || Duration.between(d.newCheckIn(), d.newCheckOut()).toHours() > 24
        || d.newCheckOut().isAfter(LocalDateTime.now(clock)))
      throw bad("Giờ điều chỉnh không hợp lệ: tối đa 24h, không ở tương lai.");
    var a = new AttendanceAdjustment();
    a.setAttendanceId(id);
    a.setAdjustedBy(uid());
    a.setOriginalCheckIn(x.getCheckInTime());
    a.setOriginalCheckOut(x.getCheckOutTime());
    a.setOriginalTotalHours(x.getTotalWorkHours());
    a.setNewCheckIn(d.newCheckIn());
    a.setNewCheckOut(d.newCheckOut());
    a.setNewTotalHours(AttendanceServiceImpl.hours(d.newCheckIn(), d.newCheckOut()));
    a.setReason(d.reason());
    a.setCreatedAt(LocalDateTime.now(clock));
    corrections.save(a);
    x.setCheckInTime(d.newCheckIn());
    x.setCheckOutTime(d.newCheckOut());
    x.setTotalWorkHours(a.getNewTotalHours());
    x.setIsAdjusted(true);
    x.setStatus(AttendanceStatus.COMPLETED);
    if (x.getShiftAssignment() != null) {
      var assignment = x.getShiftAssignment();
      assignment.setStatus(ShiftStatus.COMPLETED);
      x.setLateMinutes(
          (int)
              Math.max(
                  0, Duration.between(ShiftRules.start(assignment), d.newCheckIn()).toMinutes()));
      x.setEarlyMinutes(
          (int)
              Math.max(
                  0, Duration.between(d.newCheckOut(), ShiftRules.end(assignment)).toMinutes()));
    }
    audit("ADJUST_ATTENDANCE", "Attendance", id);
    return mapper.toResponse(x);
  }
}
