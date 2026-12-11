package com.example.project_back.service.impl;

import com.example.project_back.dto.request.OperationsRequests.Adjustment;
import com.example.project_back.entity.*;
import com.example.project_back.exception.*;
import com.example.project_back.repository.*;
import com.example.project_back.utils.SecurityUtils;
import java.math.*;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PayrollServiceImpl {
  private final UserRepository users;
  private final AttendanceRepository attendances;
  private final PayrollAdjustmentRepository adjustments;
  private final AttendanceBonusRepository bonuses;

  @Transactional(readOnly = true)
  public List<Map<String, Object>> report(LocalDate from, LocalDate to) {
    if (from.isAfter(to) || from.plusYears(1).isBefore(to))
      throw new AppException(ErrorCode.BAD_REQUEST, "Khoảng công tối đa 1 năm.");
    var result = new ArrayList<Map<String, Object>>();
    var all = attendances.findAll();
    for (var u : users.findAll()) {
      if (!"EMPLOYEE".equals(u.getRole())) continue;
      if (!SecurityUtils.isManagement() && !u.getId().equals(SecurityUtils.getCurrentUserId()))
        continue;
      BigDecimal hours = BigDecimal.ZERO,
          base = BigDecimal.ZERO,
          plus = BigDecimal.ZERO,
          minus = BigDecimal.ZERO;
      int done = 0, late = 0, early = 0, open = 0;
      for (var a : all) {
        if (!a.getUser().getId().equals(u.getId())
            || a.getWorkDate().isBefore(from)
            || a.getWorkDate().isAfter(to)) continue;
        if (a.getLateMinutes() > 0) late++;
        if (a.getEarlyMinutes() > 0) early++;
        if (a.getCheckOutTime() == null) {
          open++;
          continue;
        }
        if (a.getStatus() != com.example.project_back.constant.AttendanceStatus.COMPLETED) continue;
        done++;
        hours = hours.add(a.getTotalWorkHours());
        base =
            base.add(
                a.getTotalWorkHours()
                    .multiply(a.getHourlyRate() != null ? a.getHourlyRate() : u.getHourlyRate())
                    .multiply(
                        a.getSalaryMultiplier() != null
                            ? a.getSalaryMultiplier()
                            : BigDecimal.ONE));
      }
      var m = new LinkedHashMap<String, Object>();
      if (from.getDayOfMonth() == 1 && to.equals(from.withDayOfMonth(from.lengthOfMonth()))) {
        var adj = adjustments.findByUserIdAndMonth(u.getId(), from);
        if (adj.isPresent()) {
          plus = adj.get().getAllowance();
          minus = adj.get().getDeduction();
          m.put("notes", Optional.ofNullable(adj.get().getNotes()).orElse(""));
        }
      }
      m.put("manualAllowance",plus);
      BigDecimal monthlyBonus = BigDecimal.ZERO, cashPaid = BigDecimal.ZERO;
      for (var bonus : bonuses.findAll()) {
        if (!bonus.getUserId().equals(u.getId())) continue;
        if ("PAYROLL".equals(bonus.getPaymentMode()) && from.getDayOfMonth()==1
            && to.equals(from.withDayOfMonth(from.lengthOfMonth())) && from.equals(bonus.getPayrollMonth()))
          monthlyBonus = monthlyBonus.add(bonus.getAmount());
        if ("CASH".equals(bonus.getPaymentMode()) && !bonus.getCreatedAt().toLocalDate().isBefore(from)
            && !bonus.getCreatedAt().toLocalDate().isAfter(to)) cashPaid = cashPaid.add(bonus.getAmount());
      }
      m.put("monthlyBonus",monthlyBonus);
      m.put("cashBonusPaid",cashPaid);
      plus = plus.add(monthlyBonus);
      m.put("role",u.getRole());
      m.put("employeeId", u.getId());
      m.put("userId", u.getId());
      m.put("employeeName", u.getFullName());
      m.put("fullName", u.getFullName());
      m.put("phoneNumber", u.getPhone());
      m.put("hourlyRate", u.getHourlyRate());
      m.put("totalHours", hours);
      m.put("hours", hours);
      m.put("shiftsCount", done);
      m.put("completedShifts", done);
      m.put("lateCount", late);
      m.put("earlyCount", early);
      m.put("openShifts", open);
      m.put("baseSalary", base.setScale(0, RoundingMode.HALF_UP));
      m.put("allowance", plus);
      m.put("deduction", minus);
      var total = base.add(plus).subtract(minus).setScale(0, RoundingMode.HALF_UP);
      m.put("estimatedSalary", total);
      m.put("totalSalary", total);
      result.add(m);
    }
    return result;
  }

  @Transactional
  public void adjust(Adjustment d) {
    users.lockById(d.userId()).filter(u -> "EMPLOYEE".equals(u.getRole())).orElseThrow(() -> new AppException(ErrorCode.BAD_REQUEST,"Chủ quán chỉ quản trị, không tính lương."));
    var month = d.month().withDayOfMonth(1);
    var a = adjustments.findByUserIdAndMonth(d.userId(), month).orElseGet(PayrollAdjustment::new);
    a.setUserId(d.userId());
    a.setMonth(month);
    a.setAllowance(d.allowance());
    a.setDeduction(d.deduction());
    a.setNotes(d.notes());
    adjustments.save(a);
  }

  public String csv(LocalDate from, LocalDate to) {
    var out =
        new StringBuilder(
            "\uFEFFHọ tên,Số ca,Số giờ,Muộn,Sớm,Lương cơ bản,Phụ cấp,Thưởng lương,Đã chi thưởng từ két,Khấu trừ,Thực nhận\r\n");
    for (var m : report(from, to)) {
      String n = m.get("fullName").toString();
      if (n.matches("^[=+@-].*")) n = "'" + n;
      out.append('"').append(n.replace("\"", "\"\"")).append('"');
      for (String k :
          List.of(
              "completedShifts",
              "hours",
              "lateCount",
              "earlyCount",
              "baseSalary",
              "manualAllowance",
              "monthlyBonus",
              "cashBonusPaid",
              "deduction",
              "totalSalary")) out.append(',').append(m.get(k));
      out.append("\r\n");
    }
    return out.toString();
  }
}
