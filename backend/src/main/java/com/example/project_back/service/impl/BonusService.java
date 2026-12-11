package com.example.project_back.service.impl;
import com.example.project_back.entity.*;
import com.example.project_back.repository.*;
import com.example.project_back.exception.*;
import com.example.project_back.utils.SecurityUtils;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @RequiredArgsConstructor
public class BonusService {
 private final AttendanceBonusRepository bonuses;
 private final AttendanceRepository attendances;
 private final UserRepository users;
 private final Clock clock;
 private final NotificationService notifications;
 public record Grant(@NotNull Long attendanceId, @NotNull @DecimalMin("1") @DecimalMax("100000000") @Digits(integer=9,fraction=0) BigDecimal amount,
   @NotBlank @Pattern(regexp="CASH|PAYROLL") String paymentMode, LocalDate payrollMonth,
   @NotBlank @Size(max=500) String reason, @NotBlank @Size(max=64) String requestKey) {}
 @Transactional
 public AttendanceBonus grant(Grant d) {
   if (!SecurityUtils.isManagement()) throw new AppException(ErrorCode.FORBIDDEN);
   var attendance = attendances.findById(d.attendanceId()).orElseThrow();
   users.lockById(attendance.getUser().getId()).filter(u -> "EMPLOYEE".equals(u.getRole())).orElseThrow(() -> new AppException(ErrorCode.BAD_REQUEST,"Chủ quán không thuộc bảng thưởng/lương nhân viên."));
   var old = bonuses.findByRequestKey(d.requestKey());
   if (old.isPresent()) {
     var b=old.get();
     if (!b.getAttendanceId().equals(d.attendanceId()) || b.getAmount().compareTo(d.amount())!=0
       || !b.getPaymentMode().equals(d.paymentMode()) || !Objects.equals(b.getPayrollMonth(),d.payrollMonth())
       || !b.getReason().equals(d.reason().trim())) throw new AppException(ErrorCode.BAD_REQUEST,"Mã gửi thưởng đã dùng cho nội dung khác.");
     return b;
   }
   if (!("CASH".equals(d.paymentMode()) || "PAYROLL".equals(d.paymentMode())) || d.amount()==null || d.amount().signum()<=0)
     throw new AppException(ErrorCode.BAD_REQUEST,"Khoản thưởng không hợp lệ.");
   if ("PAYROLL".equals(d.paymentMode()) && (d.payrollMonth()==null || d.payrollMonth().getDayOfMonth()!=1))
     throw new AppException(ErrorCode.BAD_REQUEST,"Chọn tháng cộng thưởng vào lương.");
   if ("CASH".equals(d.paymentMode()) && d.payrollMonth()!=null) throw new AppException(ErrorCode.BAD_REQUEST,"Thưởng từ két không cộng vào lương tháng.");
   var b=new AttendanceBonus(); b.setAttendanceId(d.attendanceId()); b.setUserId(attendance.getUser().getId());
   b.setAmount(d.amount()); b.setPaymentMode(d.paymentMode()); b.setPayrollMonth(d.payrollMonth()); b.setReason(d.reason().trim());
   b.setGrantedBy(SecurityUtils.getCurrentUserId()); b.setCreatedAt(LocalDateTime.now(clock)); b.setRequestKey(d.requestKey());
   bonuses.saveAndFlush(b);
   notifications.notify(b.getUserId(),"Thưởng nhân viên", "CASH".equals(b.getPaymentMode())
      ? "Bạn được thưởng "+b.getAmount().toPlainString()+" VNĐ đã chi từ két: "+b.getReason()
      : "Bạn được cộng thưởng "+b.getAmount().toPlainString()+" VNĐ vào lương tháng "+b.getPayrollMonth()+": "+b.getReason(), "SYSTEM", b.getId());
   return b;
 }
 @Transactional(readOnly=true)
 public List<AttendanceBonus> list() {
   return bonuses.findAll().stream().filter(b -> SecurityUtils.isManagement() || b.getUserId().equals(SecurityUtils.getCurrentUserId())).toList();
 }
 @Transactional(readOnly=true)
 public BigDecimal cashExpenses(LocalDate day) {
   return bonuses.findAll().stream().filter(b -> "CASH".equals(b.getPaymentMode()) && b.getCreatedAt().toLocalDate().equals(day))
       .map(AttendanceBonus::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);
 }
}
