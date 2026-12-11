package com.example.project_back.service.impl;
import com.example.project_back.entity.*;
import com.example.project_back.repository.*;
import com.example.project_back.constant.*;
import com.example.project_back.exception.*;
import com.example.project_back.utils.SecurityUtils;
import java.math.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.io.*;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class MonthlyWorkbookService {
 private final UserRepository users;
 private final AttendanceRepository attendances;
 private final AttendanceBonusRepository bonuses;
 private final ShiftAssignmentRepository assignments;
 private final PayrollServiceImpl payroll;
 private static final DateTimeFormatter TIME=DateTimeFormatter.ofPattern("dd/MM HH:mm");
 private boolean within(LocalDate day,LocalDate from,LocalDate to){return !day.isBefore(from)&&!day.isAfter(to);}
 private BigDecimal pay(Attendance a){return a.getTotalWorkHours().multiply(a.getHourlyRate()!=null?a.getHourlyRate():a.getUser().getHourlyRate()).multiply(a.getSalaryMultiplier()!=null?a.getSalaryMultiplier():BigDecimal.ONE);}
 private String join(List<Attendance> rows,java.util.function.Function<Attendance,String> field){return String.join("\n",rows.stream().map(field).toList());}
 private void row(Sheet sheet,int index,CellStyle style,Object... values){
  Row row=sheet.createRow(index);for(int i=0;i<values.length;i++){Cell cell=row.createCell(i);Object v=values[i];if(v instanceof Number n)cell.setCellValue(n.doubleValue());else cell.setCellValue(v==null?"":v.toString());if(style!=null)cell.setCellStyle(style);}
 }
 private void layout(Sheet sheet,int columns,int last){
  sheet.createFreezePane(2,4);sheet.setAutoFilter(new CellRangeAddress(3,Math.max(3,last),0,columns-1));
  for(int c=0;c<columns;c++)sheet.setColumnWidth(c,(c==1?26:19)*256);
  sheet.setDefaultRowHeightInPoints(24);sheet.getPrintSetup().setLandscape(true);sheet.getPrintSetup().setPaperSize(PrintSetup.A4_PAPERSIZE);sheet.getPrintSetup().setFitWidth((short)1);sheet.setFitToPage(true);sheet.setRepeatingRows(new CellRangeAddress(0,3,-1,-1));
 }
 @Transactional(readOnly=true)
 public byte[] export(YearMonth month,Long userId){
  if(!SecurityUtils.isManagement())throw new AppException(ErrorCode.FORBIDDEN);
  var from=month.atDay(1);var to=month.atEndOfMonth();
  var staff=users.findAll().stream().filter(u->"EMPLOYEE".equals(u.getRole())&&(userId==null||u.getId().equals(userId))).sorted(Comparator.comparing(User::getId)).toList();
  if(userId!=null&&staff.isEmpty())throw new AppException(ErrorCode.BAD_REQUEST,"Chủ quán không tính lương hoặc không tìm thấy nhân viên.");
  var all=attendances.findAll().stream().filter(a->within(a.getWorkDate(),from,to)).toList();
  var planned=assignments.findByShiftDateBetween(from,to);
  var rewards=bonuses.findAll().stream().filter(b->"PAYROLL".equals(b.getPaymentMode())?from.equals(b.getPayrollMonth()):within(b.getCreatedAt().toLocalDate(),from,to)).toList();
  var summaries=payroll.report(from,to).stream().collect(java.util.stream.Collectors.toMap(m->(Long)m.get("userId"),m->m));
  try(var book=new XSSFWorkbook();var out=new ByteArrayOutputStream()){
   Font font=book.createFont();font.setBold(true);font.setColor(IndexedColors.WHITE.getIndex());
   CellStyle header=book.createCellStyle();header.setFont(font);header.setFillForegroundColor(IndexedColors.TEAL.getIndex());header.setFillPattern(FillPatternType.SOLID_FOREGROUND);header.setWrapText(true);
   CellStyle number=book.createCellStyle();number.setDataFormat(book.createDataFormat().getFormat("#,##0.####"));number.setWrapText(true);number.setVerticalAlignment(VerticalAlignment.TOP);
   var summary=book.createSheet("Tổng hợp");row(summary,0,null,"BẢNG CÔNG VÀ LƯƠNG THÁNG "+month);row(summary,1,null,"Kỳ "+from+" đến "+to,"Đủ "+month.lengthOfMonth()+" ngày","Chủ quán không tính lương");
   row(summary,3,header,"Mã NV","Họ tên","SĐT","Ca hoàn thành","Giờ đã chốt","Lương cơ bản","Phụ cấp","Thưởng lương","Đã chi từ két","Khấu trừ","Thực nhận","Công mở");int sr=4;BigDecimal grand=BigDecimal.ZERO;
   for(var u:staff){
    var m=summaries.get(u.getId());grand=grand.add((BigDecimal)m.get("totalSalary"));
    row(summary,sr++,number,u.getId(),u.getFullName(),u.getPhone(),m.get("completedShifts"),m.get("hours"),m.get("baseSalary"),m.get("manualAllowance"),m.get("monthlyBonus"),m.get("cashBonusPaid"),m.get("deduction"),m.get("totalSalary"),m.get("openShifts"));
    var sheet=book.createSheet("NV_"+u.getId());row(sheet,0,null,"BẢNG CÔNG THÁNG "+month,u.getFullName(),"SĐT: "+u.getPhone());row(sheet,1,null,"Ngày không có công vẫn hiển thị; công chưa ra ca không tính lương.");
    row(sheet,3,header,"Ngày","Ca đã chấm","Giờ vào","Giờ ra","Giờ đã chốt","Đơn giá / hệ số","Lương ca (*)","Muộn (phút)","Sớm (phút)","Chi từ két","Trạng thái / ghi chú");int r=4;
    for(LocalDate day=from;!day.isAfter(to);day=day.plusDays(1)){
     LocalDate date=day;var daily=all.stream().filter(a->a.getUser().getId().equals(u.getId())&&a.getWorkDate().equals(date)).sorted(Comparator.comparing(Attendance::getCheckInTime).thenComparing(Attendance::getId)).toList();
     var done=daily.stream().filter(a->a.getStatus()==AttendanceStatus.COMPLETED&&a.getCheckOutTime()!=null).toList();
     boolean hasPlan=planned.stream().anyMatch(a->a.getUser().getId().equals(u.getId())&&a.getShiftDate().equals(date)&&a.getStatus()!=ShiftStatus.CANCELLED);
     var hours=done.stream().map(Attendance::getTotalWorkHours).reduce(BigDecimal.ZERO,BigDecimal::add);var money=done.stream().map(this::pay).reduce(BigDecimal.ZERO,BigDecimal::add);
     var cash=rewards.stream().filter(b->b.getUserId().equals(u.getId())&&"CASH".equals(b.getPaymentMode())&&b.getCreatedAt().toLocalDate().equals(date)).map(AttendanceBonus::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);
     String state=daily.isEmpty()?(hasPlan?"Có lịch, chưa có công":"Không phát sinh công"):daily.stream().anyMatch(a->a.getStatus()==AttendanceStatus.CHECKED_IN)?"Có công mở, chưa tính phần chưa ra ca":"Đã ghi nhận";
     String notes=join(daily,a->a.getNotes()==null?"":a.getNotes()).strip();
     row(sheet,r,number,date.toString(),join(daily,a->a.getShiftTemplate().getName()),join(daily,a->TIME.format(a.getCheckInTime())),join(daily,a->a.getCheckOutTime()==null?"Chưa ra ca":TIME.format(a.getCheckOutTime())),hours,join(done,a->(a.getHourlyRate()!=null?a.getHourlyRate():u.getHourlyRate()).toPlainString()+" × "+(a.getSalaryMultiplier()!=null?a.getSalaryMultiplier():BigDecimal.ONE).toPlainString()),money,daily.stream().mapToInt(a->a.getLateMinutes()).sum(),daily.stream().mapToInt(a->a.getEarlyMinutes()).sum(),cash,state+(notes.isBlank()?"":"\n"+notes));
     sheet.getRow(r++).setHeightInPoints(Math.max(24,daily.size()*20));
    }
    layout(sheet,11,r-1);sheet.setColumnWidth(10,45*256);
    row(sheet,r+1,header,"TỔNG THÁNG","Ca: "+m.get("completedShifts"),"Công mở: "+m.get("openShifts"),"",m.get("hours"),"Lương cơ bản",m.get("baseSalary"));
    row(sheet,r+2,number,"Phụ cấp",m.get("manualAllowance"),"Thưởng lương",m.get("monthlyBonus"),"Khấu trừ",m.get("deduction"));
    row(sheet,r+3,number,"Đã chi từ két",m.get("cashBonusPaid"),"Không cộng lại vào lương");row(sheet,r+4,number,"THỰC NHẬN",m.get("totalSalary"));
    row(sheet,r+6,null,"(*) Lương ca giữ phần lẻ; tổng tháng làm tròn VNĐ một lần. Thưởng lương tính theo kỳ, không phân bổ giả vào ngày.");
   }
   row(summary,sr+1,number,"TỔNG THỰC NHẬN",grand);layout(summary,12,sr-1);
   var ledger=book.createSheet("Thưởng");row(ledger,0,null,"SỔ THƯỞNG THÁNG "+month);row(ledger,1,null,"CASH đã chi ngay; PAYROLL cộng đúng kỳ, không tính trùng.");row(ledger,3,header,"Mã thưởng","Nhân viên","Mã công","Số tiền","Hình thức","Kỳ lương","Ngày ghi","Lý do");int lr=4;
   var ids=staff.stream().map(User::getId).collect(java.util.stream.Collectors.toSet());
   for(var b:rewards)if(ids.contains(b.getUserId()))row(ledger,lr++,number,b.getId(),users.findById(b.getUserId()).orElseThrow().getFullName(),b.getAttendanceId(),b.getAmount(),"CASH".equals(b.getPaymentMode())?"Đã chi từ két":"Cộng vào lương",b.getPayrollMonth(),b.getCreatedAt().format(TIME),b.getReason());
   layout(ledger,8,lr-1);ledger.setColumnWidth(7,45*256);book.write(out);return out.toByteArray();
  }catch(IOException e){throw new AppException(ErrorCode.BAD_REQUEST,"Không tạo được Excel tháng. Hãy thử lại.");}
 }
}
