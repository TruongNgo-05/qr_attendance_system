package com.example.project_back;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.project_back.constant.*;
import com.example.project_back.dto.request.*;
import com.example.project_back.dto.request.OperationsRequests.*;
import com.example.project_back.entity.*;
import com.example.project_back.exception.*;
import com.example.project_back.repository.*;
import com.example.project_back.security.*;
import com.example.project_back.service.impl.*;
import com.example.project_back.utils.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class WorkflowTest {
  @Autowired UserRepository users;
  @Autowired ShiftTemplateRepository templates;
  @Autowired ShiftAssignmentRepository assignments;
  @Autowired AttendanceRepository attendances;
  @Autowired OtpVerificationRepository otps;
  @Autowired ShiftRegistrationRepository registrations;
  @Autowired OtpService otp;
  @Autowired ScheduleServiceImpl schedule;
  @Autowired AttendanceServiceImpl attendance;
  @Autowired ShiftExchangeServiceImpl approval;
  @Autowired OperationsServiceImpl operations;
  @Autowired PayrollServiceImpl payroll;
  @Autowired MonthlyWorkbookService monthlyWorkbook;
  @Autowired MockMvc mvc;
  @Autowired Clock clock;
  @Autowired WeeklyRegistrationService weekly;
  @Autowired HandoverService handovers;
  @Autowired ShopLocationService location;
  @Autowired UserServiceImpl accounts;
  @Autowired BonusService bonuses;
  @Autowired AiScheduleService aiSchedules;
  @org.springframework.boot.test.mock.mockito.MockBean GeminiVisionClient gemini;
  @Autowired AttendanceBonusRepository bonusRecords;
  @Autowired QrCodeUtil qr;
  @Autowired ShopSettingRepository shopSettings;
  @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;
  @Autowired jakarta.persistence.EntityManager entityManager;
  @Autowired JwtTokenProvider jwt;
  User admin, an, binh;
  ShiftTemplate morning, part;

  @BeforeEach
  void setup() {
    shopSettings.saveAndFlush(ShopSetting.builder().settingKey(ShopLocationService.KEY)
        .settingValue("{\"latitude\":21,\"longitude\":105}").dataType("STRING").build());
    shopSettings.saveAndFlush(ShopSetting.builder().settingKey(QrCodeUtil.SETTING_KEY)
        .settingValue(UUID.randomUUID().toString()).dataType("STRING").build());
    admin = user("Admin", "0901234567", "ADMIN");
    an = user("An", "0912345678", "EMPLOYEE");
    binh = user("Bình", "0934567890", "EMPLOYEE");
    morning = template("Sáng", "MORNING", LocalTime.of(6, 30), LocalTime.of(12, 30));
    part = template("Part-time", "PART", LocalTime.of(9, 0), LocalTime.of(13, 0));
    as(admin);
  }

  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
  }

  User user(String name, String phone, String role) {
    return users.save(
        User.builder()
            .fullName(name)
            .phoneNumber(phone)
            .email(phone + "@example.test")
            .password("unused")
            .role(role)
            .position("Pha chế")
            .hourlyRate(new BigDecimal("30000"))
            .isActive(true)
            .build());
  }

  ShiftTemplate template(String name, String code, LocalTime start, LocalTime end) {
    return templates.save(
        ShiftTemplate.builder()
            .name(name)
            .code(code)
            .startTime(start)
            .plannedEndTime(end)
            .salaryMultiplier(BigDecimal.ONE)
            .build());
  }

  void as(User u) {
    var p = UserPrincipal.create(u);
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(p, null, p.getAuthorities()));
  }

  LocalDate tomorrow() {
    return LocalDate.now(clock).plusDays(1);
  }

  ShiftAssignment assign(User u, ShiftTemplate t, LocalDate d) {
    var out =
        schedule.assignShift(
            AssignShiftRequest.builder()
                .userId(u.getId())
                .shiftTemplateId(t.getId())
                .workDate(d)
                .build());
    return assignments.findById(out.getId()).orElseThrow();
  }

  ShiftAssignment current() {
    var a = new ShiftAssignment();
    a.setUser(an);
    a.setAssignedBy(admin);
    a.setShiftTemplate(morning);
    a.setShiftDate(LocalDate.now(clock));
    a.setStartTime(LocalTime.now(clock).minusMinutes(20));
    a.setEndTime(LocalTime.now(clock).plusHours(1));
    a.setStatus(ShiftStatus.SCHEDULED);
    a.setHourlyRate(an.getHourlyRate());
    a.setSalaryMultiplier(BigDecimal.ONE);
    return assignments.save(a);
  }

  CheckInRequest in(ShiftAssignment a) {
    return CheckInRequest.builder().latitude(new BigDecimal("21")).longitude(new BigDecimal("105")).accuracyMeters(BigDecimal.ONE)
        .shiftAssignmentId(a.getId())
        .qrCode(qr.generateQrToken())
        .build();
  }


  com.example.project_back.dto.response.AttendanceResponse finishHandover(Long id, String qrCode) {
    return handovers.finish(id, new HandoverRequests.Finish(qrCode,new BigDecimal("21"),new BigDecimal("105"),BigDecimal.ONE));
  }

  @Test
  void gpsOutsideFiveMetersCannotPunch() {
    var a=current(); as(an);
    var d=in(a); d.setLatitude(new BigDecimal("21.0001"));
    var error=assertThrows(AppException.class, () -> attendance.checkIn(d));
    assertEquals("Bạn đang ngoài vùng chấm công",error.getMessage());
    assertEquals(0,attendances.count());
    assertThrows(AppException.class, () -> location.requireInside(new BigDecimal("21"),new BigDecimal("105"),new BigDecimal("15")));
    assertThrows(AppException.class, () -> location.requireInside(null,null,null));
    location.requireInside(new BigDecimal("21.00002"),new BigDecimal("105"),BigDecimal.ONE);
  }

  @Test
  void gpsBlocksCheckoutAndHandoverOutsideZone() {
    var request=handoverRequest(); acceptHandover(request.getId());
    assertThrows(AppException.class, () -> handovers.finish(request.getId(),new HandoverRequests.Finish(
      qr.generateQrToken(),new BigDecimal("21.0001"),new BigDecimal("105"),BigDecimal.ONE)));
    as(an); var source=attendances.findAll().get(0);
    var d=CheckOutRequest.builder().attendanceId(source.getId()).qrCode(qr.generateQrToken())
      .latitude(new BigDecimal("21.0001")).longitude(new BigDecimal("105")).accuracyMeters(BigDecimal.ONE).build();
    assertThrows(AppException.class, () -> attendance.checkOut(d));
    assertEquals(AttendanceStatus.CHECKED_IN,source.getStatus());
  }

  @Test
  void onlyAdminCanChangeShopCenter() throws Exception {
    String token=jwt.generateTokenFromUser(an.getId(),an.getPhone(),an.getRole());
    SecurityContextHolder.clearContext();
    mvc.perform(put("/api/attendance-location").header("Authorization","Bearer "+token)
      .contentType("application/json").content("{\"latitude\":22,\"longitude\":106}"))
      .andExpect(status().isForbidden());
    as(admin);
    location.save(new ShopLocationService.Center(new BigDecimal("22"),new BigDecimal("106")));
    assertThrows(AppException.class, () -> location.requireInside(new BigDecimal("21"),new BigDecimal("105"),BigDecimal.ONE));
    location.requireInside(new BigDecimal("22"),new BigDecimal("106"),BigDecimal.ONE);
  }

  @Test
  void deletingAccountHidesItAndRejectsExistingTokenButKeepsHistory() throws Exception {
    var a=assign(an,morning,tomorrow());
    String token=jwt.generateTokenFromUser(an.getId(),an.getPhone(),an.getRole());
    as(admin); accounts.deleteUser(an.getId());
    assertNotNull(users.findById(an.getId()).orElseThrow().getDeletedAt());
    assertTrue(accounts.getAllUsers().stream().noneMatch(x -> x.getId().equals(an.getId())));
    assertEquals(an.getId(),assignments.findById(a.getId()).orElseThrow().getUser().getId());
    assertThrows(AppException.class, () -> accounts.deleteUser(admin.getId()));
    SecurityContextHolder.clearContext();
    mvc.perform(get("/api/auth/me").header("Authorization","Bearer "+token)).andExpect(status().isUnauthorized());
  }

  @Test
  void cannotDeleteEmployeeInAnOpenShift() {
    var a=current(); as(an); attendance.checkIn(in(a)); as(admin);
    assertThrows(AppException.class, () -> accounts.deleteUser(an.getId()));
    assertNull(an.getDeletedAt());
  }

  @Test
  void cashRewardDoesNotDoubleCountInMonthlyPayrollAndRetryIsSafe() {
    var a=current(); as(an); var check=attendance.checkIn(in(a));
    var source=attendances.findById(check.getId()).orElseThrow(); source.setCheckInTime(LocalDateTime.now(clock).minusHours(1));
    attendance.checkOut(CheckOutRequest.builder().attendanceId(check.getId()).qrCode(qr.generateQrToken())
      .latitude(new BigDecimal("21")).longitude(new BigDecimal("105")).accuracyMeters(BigDecimal.ONE).build());
    as(admin);
    var month=LocalDate.now(clock).withDayOfMonth(1);
    var cash=new BonusService.Grant(check.getId(),new BigDecimal("50000"),"CASH",null,"Đông khách","cash-1");
    var first=bonuses.grant(cash); assertEquals(first.getId(),bonuses.grant(cash).getId());
    bonuses.grant(new BonusService.Grant(check.getId(),new BigDecimal("100000"),"PAYROLL",month,"Đông khách","salary-1"));
    assertEquals(2,bonusRecords.count());
    var report=payroll.report(month,month.withDayOfMonth(month.lengthOfMonth())).stream()
      .filter(x -> x.get("userId").equals(an.getId())).findFirst().orElseThrow();
    assertEquals(0,new BigDecimal("100000").compareTo((BigDecimal)report.get("monthlyBonus")));
    assertEquals(0,new BigDecimal("50000").compareTo((BigDecimal)report.get("cashBonusPaid")));
    assertEquals(0,((BigDecimal)report.get("baseSalary")).add(new BigDecimal("100000")).compareTo((BigDecimal)report.get("totalSalary")));
    assertEquals(0,new BigDecimal("50000").compareTo(bonuses.cashExpenses(LocalDate.now(clock))));
    as(an); assertThrows(AppException.class, () -> bonuses.grant(cash));
  }


  @Test
  void monthlyExcelHasEveryDayAndOneSheetPerEmployee() throws Exception {
    for(var ym:List.of(YearMonth.of(2026,11),YearMonth.of(2026,12),YearMonth.of(2024,2),YearMonth.of(2025,2))) {
      try(var book=new org.apache.poi.xssf.usermodel.XSSFWorkbook(new java.io.ByteArrayInputStream(monthlyWorkbook.export(ym,null)))) {
        assertNotNull(book.getSheet("Tổng hợp"));assertNotNull(book.getSheet("Thưởng"));
        assertNull(book.getSheet("NV_"+admin.getId()));assertNotNull(book.getSheet("NV_"+binh.getId()));
        var sheet=book.getSheet("NV_"+an.getId());
        for(int day=1;day<=ym.lengthOfMonth();day++){assertEquals(ym.atDay(day).toString(),sheet.getRow(3+day).getCell(0).getStringCellValue());assertEquals(0,sheet.getRow(3+day).getCell(4).getNumericCellValue());}
      }
    }
    an.setFullName("=2+2");
    try(var book=new org.apache.poi.xssf.usermodel.XSSFWorkbook(new java.io.ByteArrayInputStream(monthlyWorkbook.export(YearMonth.of(2026,11),an.getId())))){
      assertEquals(3,book.getNumberOfSheets());assertNull(book.getSheet("NV_"+binh.getId()));
      var row=book.getSheet("Tổng hợp").getRow(4);assertEquals(org.apache.poi.ss.usermodel.CellType.STRING,row.getCell(1).getCellType());assertEquals("=2+2",row.getCell(1).getStringCellValue());assertEquals("0912345678",row.getCell(2).getStringCellValue());
    }
  }

  @Test
  void monthlyWorkbookUsesActualRatesAndDoesNotCountOpenWorkOrCashTwice() throws Exception {
    var ym=YearMonth.from(LocalDate.now(clock));var date=ym.atEndOfMonth();
    var a=current();a.setShiftDate(date);a.setStatus(ShiftStatus.COMPLETED);
    var first=new Attendance();first.setUser(an);first.setShiftAssignment(a);first.setShiftTemplate(morning);first.setWorkDate(date);first.setCheckInTime(date.atTime(8,0));first.setCheckOutTime(date.atTime(12,0));first.setStatus(AttendanceStatus.COMPLETED);first.setTotalWorkHours(new BigDecimal("4"));first.setHourlyRate(new BigDecimal("30000"));first.setSalaryMultiplier(BigDecimal.ONE);attendances.saveAndFlush(first);
    var second=new Attendance();second.setUser(an);second.setShiftTemplate(morning);second.setWorkDate(date);second.setCheckInTime(date.atTime(13,0));second.setCheckOutTime(date.atTime(15,0));second.setStatus(AttendanceStatus.COMPLETED);second.setTotalWorkHours(new BigDecimal("2"));second.setHourlyRate(new BigDecimal("40000"));second.setSalaryMultiplier(new BigDecimal("1.5"));attendances.saveAndFlush(second);
    var open=new Attendance();open.setUser(an);open.setShiftTemplate(morning);open.setWorkDate(date);open.setCheckInTime(date.atTime(16,0));open.setHourlyRate(new BigDecimal("99999"));open.setSalaryMultiplier(BigDecimal.ONE);attendances.saveAndFlush(open);
    bonuses.grant(new BonusService.Grant(first.getId(),new BigDecimal("50000"),"CASH",null,"Đông khách","excel-cash"));bonuses.grant(new BonusService.Grant(first.getId(),new BigDecimal("100000"),"PAYROLL",ym.atDay(1),"Đông khách","excel-payroll"));
    payroll.adjust(new Adjustment(an.getId(),ym.atDay(1),new BigDecimal("5000"),new BigDecimal("10000"),"Đối soát"));
    byte[] bytes=monthlyWorkbook.export(ym,an.getId());
    try(var book=new org.apache.poi.xssf.usermodel.XSSFWorkbook(new java.io.ByteArrayInputStream(bytes))){
      var row=book.getSheet("NV_"+an.getId()).getRow(3+date.getDayOfMonth());assertEquals(6,row.getCell(4).getNumericCellValue());assertEquals(240000,row.getCell(6).getNumericCellValue());assertTrue(row.getCell(3).getStringCellValue().contains("Chưa ra ca"));
      var summary=book.getSheet("Tổng hợp").getRow(4);assertEquals(100000,summary.getCell(7).getNumericCellValue());assertEquals(50000,summary.getCell(8).getNumericCellValue());assertEquals(335000,summary.getCell(10).getNumericCellValue());assertEquals(1,summary.getCell(11).getNumericCellValue());
    }
    java.nio.file.Files.write(java.nio.file.Path.of("target/monthly-report-test.xlsx"),bytes);
  }

  @Test
  void monthlyExportEndpointIsAdminOnly() throws Exception {
    String staff=jwt.generateTokenFromUser(an.getId(),an.getPhone(),an.getRole()),owner=jwt.generateTokenFromUser(admin.getId(),admin.getPhone(),admin.getRole());SecurityContextHolder.clearContext();
    mvc.perform(get("/api/reports/monthly/export").param("month","2026-11").header("Authorization","Bearer "+staff)).andExpect(status().isForbidden());
    mvc.perform(get("/api/reports/monthly/export").param("month","bad").header("Authorization","Bearer "+owner)).andExpect(status().isBadRequest());
    mvc.perform(get("/api/reports/monthly/export").param("month","2026-11").param("userId",an.getId().toString()).header("Authorization","Bearer "+owner)).andExpect(status().isOk()).andExpect(header().string("Content-Type","application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
  }

  @Test
  void ownerIsExcludedEvenWhenLegacyAttendanceExists() throws Exception {
    var date=LocalDate.now(clock);var legacy=new Attendance();legacy.setUser(admin);legacy.setShiftTemplate(morning);legacy.setWorkDate(date);legacy.setCheckInTime(date.atTime(8,0));legacy.setCheckOutTime(date.atTime(12,0));legacy.setStatus(AttendanceStatus.COMPLETED);legacy.setTotalWorkHours(new BigDecimal("4"));legacy.setHourlyRate(new BigDecimal("999999"));legacy.setSalaryMultiplier(BigDecimal.ONE);attendances.saveAndFlush(legacy);
    var month=YearMonth.from(date);
    assertTrue(payroll.report(month.atDay(1),month.atEndOfMonth()).stream().noneMatch(x->x.get("userId").equals(admin.getId())));
    try(var book=new org.apache.poi.xssf.usermodel.XSSFWorkbook(new java.io.ByteArrayInputStream(monthlyWorkbook.export(month,null)))){assertNull(book.getSheet("NV_"+admin.getId()));}
    assertThrows(AppException.class,()->monthlyWorkbook.export(month,admin.getId()));
    assertThrows(AppException.class,()->payroll.adjust(new Adjustment(admin.getId(),month.atDay(1),BigDecimal.ONE,BigDecimal.ZERO,"Owner")));
    assertThrows(AppException.class,()->bonuses.grant(new BonusService.Grant(legacy.getId(),BigDecimal.TEN,"CASH",null,"Owner","owner-bonus")));
  }

  @Test
  void ownerCannotReceiveAssignmentOrPunchStaffAttendance() throws Exception {
    assertThrows(AppException.class,()->assign(admin,morning,tomorrow()));
    var a=current();String token=jwt.generateTokenFromUser(admin.getId(),admin.getPhone(),admin.getRole());SecurityContextHolder.clearContext();
    mvc.perform(post("/api/attendances/check-in").header("Authorization","Bearer "+token).contentType("application/json").content("{\"shiftAssignmentId\":"+a.getId()+",\"qrCode\":\"qr\",\"latitude\":21,\"longitude\":105,\"accuracyMeters\":1}" )).andExpect(status().isForbidden());
  }

  @Test
  void ownerAccountDoesNotStoreStaffHourlyRate() throws Exception {
    String token=jwt.generateTokenFromUser(admin.getId(),admin.getPhone(),admin.getRole());SecurityContextHolder.clearContext();
    mvc.perform(post("/api/users").header("Authorization","Bearer "+token).contentType("application/json").content("{\"phone\":\"0987654321\",\"email\":\"owner2@example.test\",\"fullName\":\"Owner2\",\"hourlyRate\":80000,\"role\":\"ADMIN\"}"))
      .andExpect(status().isOk()).andExpect(jsonPath("$.data.hourlyRate").value(0));
    assertEquals(0,users.findByIdentifier("owner2@example.test").orElseThrow().getHourlyRate().signum());
  }

  @Test
  void phoneLogin() {
    var c = otp.request(an.getPhone());
    assertTrue(c.get("maskedEmail").toString().contains("***"));
    assertNotNull(otp.verify(an.getPhone(), (String) c.get("devCode")).get("accessToken"));
  }

  @Test
  void emailLogin() {
    assertNotNull(otp.request(an.getEmail().toUpperCase()).get("devCode"));
  }

  @Test
  void otpHashedAndSingleUse() {
    var c = otp.request(an.getPhone());
    assertNotEquals(
        c.get("devCode"),
        otps.findTopByPhoneNumberOrderByIdDesc(an.getPhone()).orElseThrow().getOtpHash());
    otp.verify(an.getPhone(), (String) c.get("devCode"));
    assertThrows(AppException.class, () -> otp.verify(an.getPhone(), (String) c.get("devCode")));
  }

  @Test
  void resendCannotBypassWithEmail() {
    otp.request(an.getPhone());
    assertThrows(AppException.class, () -> otp.request(an.getEmail()));
  }

  @Test
  void otpMaxAttempts() {
    var c = otp.request(an.getPhone());
    String correct = (String) c.get("devCode"),
        wrong = correct.equals("000000") ? "111111" : "000000";
    for (int i = 0; i < 5; i++)
      assertThrows(AppException.class, () -> otp.verify(an.getPhone(), wrong));
    assertThrows(AppException.class, () -> otp.verify(an.getPhone(), correct));
  }

  @Test
  void expiredOtp() {
    var c = otp.request(an.getPhone());
    otps.findTopByPhoneNumberOrderByIdDesc(an.getPhone())
        .orElseThrow()
        .setExpiresAt(LocalDateTime.now(clock).minusSeconds(1));
    assertThrows(AppException.class, () -> otp.verify(an.getPhone(), (String) c.get("devCode")));
  }

  @Test
  void inactiveLogin() {
    an.setActive(false);
    assertThrows(AppException.class, () -> otp.request(an.getPhone()));
  }

  @Test
  void overlappingDifferentTemplates() {
    assign(an, morning, tomorrow());
    assertThrows(AppException.class, () -> assign(an, part, tomorrow()));
  }

  @Test
  void adjacentAllowed() {
    assign(an, morning, tomorrow());
    var t = template("Chiều", "AFTERNOON", LocalTime.of(12, 30), LocalTime.of(18, 0));
    assertNotNull(assign(an, t, tomorrow()));
  }

  @Test
  void overnightConflict() {
    var t = template("Đêm", "NIGHT", LocalTime.of(22, 0), LocalTime.of(8, 0));
    assign(an, t, tomorrow());
    assertThrows(AppException.class, () -> assign(an, morning, tomorrow().plusDays(1)));
  }



  @Test
  void roleMigrationPreservesEmployeeAndSchedule() throws Exception {
    assign(an, morning, tomorrow());
    assignments.flush();
    an.setRole("MANAGER");
    users.saveAndFlush(an);
    long userCount = users.count(), assignmentCount = assignments.count();
    try (var stream = new org.springframework.core.io.ClassPathResource(
        "db/migration/V4__admin_employee_roles.sql").getInputStream()) {
      jdbc.execute(new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
    }
    entityManager.refresh(an);
    assertEquals("EMPLOYEE", an.getRole());
    assertEquals(userCount, users.count());
    assertEquals(assignmentCount, assignments.count());
    entityManager.refresh(admin);
    assertEquals("ADMIN", admin.getRole());
  }

  @Test
  void legacyManagerHasNoManagementAccess() throws Exception {
    an.setRole("MANAGER");
    users.saveAndFlush(an);
    as(an);
    assertFalse(SecurityUtils.isManagement());
    String token = jwt.generateTokenFromUser(an.getId(), an.getPhone(), "MANAGER");
    SecurityContextHolder.clearContext();
    mvc.perform(get("/api/attendances/qr").header("Authorization", "Bearer " + token))
        .andExpect(status().isForbidden());
    mvc.perform(put("/api/settings/grace_period_late_minutes")
        .header("Authorization", "Bearer " + token).contentType("application/json")
        .content("{\"settingValue\":\"5\"}"))
        .andExpect(status().isForbidden());
  }

  @Test
  void staleAdminTokenCannotKeepPrivilegesAfterDowngrade() throws Exception {
    String token = jwt.generateTokenFromUser(an.getId(), an.getPhone(), "ADMIN");
    an.setRole("EMPLOYEE");
    users.saveAndFlush(an);
    SecurityContextHolder.clearContext();
    mvc.perform(get("/api/attendances/qr").header("Authorization", "Bearer " + token))
        .andExpect(status().isForbidden());
  }


  @Test
  void adminCreatesEmployeeWithoutJobPosition() throws Exception {
    String token = jwt.generateTokenFromUser(admin.getId(), admin.getPhone(), "ADMIN");
    SecurityContextHolder.clearContext();
    mvc.perform(post("/api/users").header("Authorization", "Bearer " + token)
        .contentType("application/json")
        .content("{\"phone\":\"0987654321\",\"email\":\"new@example.test\",\"fullName\":\"New\",\"hourlyRate\":30000,\"role\":\"EMPLOYEE\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.role").value("EMPLOYEE"))
        .andExpect(jsonPath("$.data.position").doesNotExist());
    assertTrue(users.existsByPhone("0987654321"));
  }

  @Test
  void cannotCreateManagerRole() throws Exception {
    String token = jwt.generateTokenFromUser(admin.getId(), admin.getPhone(), "ADMIN");
    SecurityContextHolder.clearContext();
    mvc.perform(post("/api/users").header("Authorization", "Bearer " + token)
        .contentType("application/json")
        .content("{\"phone\":\"0987654321\",\"email\":\"new@example.test\",\"fullName\":\"New\",\"position\":\"Barista\",\"hourlyRate\":30000,\"role\":\"MANAGER\"}"))
        .andExpect(status().isBadRequest());
    assertFalse(users.existsByPhone("0987654321"));
  }

  @Test
  void fixedQrPersistsAndRotationRevokesPrevious() {
    String first = qr.generateQrToken();
    assertEquals(first, qr.generateQrToken());
    assertTrue(qr.validateQrToken(first));
    qr.rotate();
    String next = qr.generateQrToken();
    assertNotEquals(first, next);
    assertFalse(qr.validateQrToken(first));
    assertTrue(qr.validateQrToken(next));
    assertEquals(next, qr.generateQrToken());
  }

  @Test
  void onlyAdminCanRotateQr() throws Exception {
    for (String role : List.of("EMPLOYEE", "MANAGER")) {
      an.setRole(role);
      users.saveAndFlush(an);
      String token = jwt.generateTokenFromUser(an.getId(), an.getPhone(), role);
      String before = qr.generateQrToken();
      SecurityContextHolder.clearContext();
      mvc.perform(post("/api/attendances/qr/rotate").header("Authorization", "Bearer " + token))
          .andExpect(status().isForbidden());
      assertEquals(before, qr.generateQrToken());
    }
    String token = jwt.generateTokenFromUser(admin.getId(), admin.getPhone(), "ADMIN");
    String old = qr.generateQrToken();
    SecurityContextHolder.clearContext();
    mvc.perform(post("/api/attendances/qr/rotate").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk());
    assertFalse(qr.validateQrToken(old));
  }

  @Test
  void qrCannotBeChangedThroughGenericSettings() throws Exception {
    String token = jwt.generateTokenFromUser(admin.getId(), admin.getPhone(), "ADMIN");
    String old = qr.generateQrToken();
    SecurityContextHolder.clearContext();
    mvc.perform(put("/api/settings/" + QrCodeUtil.SETTING_KEY)
        .header("Authorization", "Bearer " + token).contentType("application/json")
        .content("{\"settingValue\":\"bypass\"}"))
        .andExpect(status().isForbidden());
    assertEquals(old, qr.generateQrToken());
  }

  @Test
  void tamperedQr() {
    String token = qr.generateQrToken();
    assertTrue(qr.validateQrToken(token));
    assertFalse(qr.validateQrToken(token + "changed"));
    assertFalse(qr.validateQrToken(null));
  }

  @Test
  void cannotCheckInOtherUser() {
    var a = current();
    as(binh);
    assertThrows(AppException.class, () -> attendance.checkIn(in(a)));
  }

  @Test
  void duplicateCheckIn() {
    var a = current();
    as(an);
    attendance.checkIn(in(a));
    assertThrows(AppException.class, () -> attendance.checkIn(in(a)));
  }

  @Test
  void noFutureCheckIn() {
    var a = assign(an, morning, tomorrow());
    as(an);
    assertThrows(AppException.class, () -> attendance.checkIn(in(a)));
  }

  @Test
  void checkoutNeedsQrAndOwner() {
    var a = current();
    as(an);
    var x = attendance.checkIn(in(a));
    as(binh);
    assertThrows(
        AppException.class,
        () ->
            attendance.checkOut(
                CheckOutRequest.builder().latitude(new BigDecimal("21")).longitude(new BigDecimal("105")).accuracyMeters(BigDecimal.ONE)
                    .attendanceId(x.getId())
                    .qrCode(qr.generateQrToken())
                    .build()));
    as(an);
    assertThrows(
        AppException.class,
        () -> attendance.checkOut(CheckOutRequest.builder().latitude(new BigDecimal("21")).longitude(new BigDecimal("105")).accuracyMeters(BigDecimal.ONE).attendanceId(x.getId()).build()));
  }

  @Test
  void checkoutComputesHours() {
    var a = current();
    as(an);
    var x = attendance.checkIn(in(a));
    attendances
        .findById(x.getId())
        .orElseThrow()
        .setCheckInTime(LocalDateTime.now(clock).minusHours(1));
    var done =
        attendance.checkOut(
            CheckOutRequest.builder().latitude(new BigDecimal("21")).longitude(new BigDecimal("105")).accuracyMeters(BigDecimal.ONE).attendanceId(x.getId()).qrCode(qr.generateQrToken()).build());
    assertTrue(done.getWorkHours().compareTo(BigDecimal.ONE) >= 0);
    assertTrue(done.getEarlyLeaveMinutes() > 0);
    assertTrue(done.getLateMinutes() > 0);
    assertEquals(ShiftStatus.COMPLETED, a.getStatus());
  }

  CreateShiftExchangeRequest exchange(ShiftAssignment a, ShiftAssignment z) {
    return CreateShiftExchangeRequest.builder()
        .requesterShiftId(a.getId())
        .targetUserId(z.getUser().getId())
        .targetShiftId(z.getId())
        .reason("Bận học")
        .build();
  }

  @Test
  void peerAcceptanceImmediatelySwapsSchedules() {
    var a = assign(an, morning, tomorrow());
    var z = assign(binh, morning, tomorrow().plusDays(1));
    as(an);
    var x = approval.createExchangeRequest(exchange(a, z));
    as(binh);
    var accepted =
        approval.respondToExchangeRequest(
            x.getId(), PartnerDecisionRequest.builder().accept(true).build());
    assertEquals(RequestStatus.APPROVED, accepted.getStatus());
    assertEquals(binh.getId(), a.getUser().getId());
    assertEquals(an.getId(), z.getUser().getId());
  }

  @Test
  void adminCannotRespondForPartner() {
    var a = assign(an, morning, tomorrow());
    var z = assign(binh, morning, tomorrow().plusDays(1));
    as(an);
    var x = approval.createExchangeRequest(exchange(a, z));
    as(admin);
    assertThrows(AppException.class, () -> approval.approve(x.getId(), true, false));
  }

  @Test
  void peerAcceptanceRechecksConflicts() {
    var a = assign(an, morning, tomorrow());
    var z = assign(binh, morning, tomorrow().plusDays(1));
    assign(binh, part, tomorrow());
    as(an);
    var x = approval.createExchangeRequest(exchange(a, z));
    as(binh);
    assertThrows(AppException.class, () -> approval.respondToExchangeRequest(
        x.getId(), PartnerDecisionRequest.builder().accept(true).build()));
    assertEquals(an.getId(), a.getUser().getId());
  }

  @Test
  void leaveCancelsShift() {
    var a = assign(an, morning, tomorrow());
    as(an);
    var x = (LeaveRequest) operations.leave(new Leave(a.getId(), "Bận"));
    as(admin);
    operations.approveLeave(x.getId(), true);
    assertEquals(ShiftStatus.CANCELLED, a.getStatus());
    assertThrows(AppException.class, () -> operations.approveLeave(x.getId(), true));
  }

  @Test
  void noSelfApproval() {
    var a = assign(an, morning, tomorrow());
    as(an);
    var x = (LeaveRequest) operations.leave(new Leave(a.getId(), "Bận"));
    assertThrows(AppException.class, () -> operations.approveLeave(x.getId(), true));
  }



  com.example.project_back.dto.response.ShiftReplacementResponse handoverRequest() {
    var a = current();
    as(an);
    var checked = attendance.checkIn(in(a));
    attendances.findById(checked.getId()).orElseThrow().setCheckInTime(LocalDateTime.now(clock).minusMinutes(5));
    return handovers.create(new HandoverRequests.Create(binh.getId(), "Bận đột xuất"));
  }

  void acceptHandover(Long id) {
    as(binh);
    var response = approval.respondToReplacementRequest(id, PartnerDecisionRequest.builder().accept(true).build());
    assertEquals(RequestStatus.APPROVED, response.getStatus());
  }

  @Test
  void handoverOnlyPunchesAtRecipientQrAndIsIdempotent() {
    binh.setHourlyRate(new BigDecimal("40000"));
    var request = handoverRequest();
    var source = attendances.findAll().get(0);
    Long originalUser = source.getUser().getId();
    var originalRate = source.getHourlyRate();
    acceptHandover(request.getId());
    assertEquals(AttendanceStatus.CHECKED_IN, source.getStatus());
    assertEquals(1, attendances.count());
    assertEquals(1, assignments.count());
    var target = finishHandover(request.getId(), qr.generateQrToken());
    assertEquals(source.getCheckOutTime(), target.getCheckInTime());
    assertEquals(AttendanceStatus.COMPLETED, source.getStatus());
    assertEquals(originalUser, source.getUser().getId());
    assertEquals(originalRate, source.getHourlyRate());
    assertEquals(0, source.getEarlyMinutes());
    var next = attendances.findById(target.getId()).orElseThrow();
    assertEquals(binh.getId(), next.getUser().getId());
    assertEquals(0, new BigDecimal("40000").compareTo(next.getHourlyRate()));
    assertEquals(source.getShiftAssignment().getEndTime(), next.getShiftAssignment().getStartTime());
    assertEquals(target.getId(), finishHandover(request.getId(), qr.generateQrToken()).getId());
    assertEquals(2, attendances.count());
    assertEquals(2, assignments.count());
  }

  @Test
  void handoverRequiresRecipientAcceptanceAndValidQr() {
    var request = handoverRequest();
    assertThrows(AppException.class, () -> handovers.create(new HandoverRequests.Create(binh.getId(), "Lặp lại")));
    as(binh);
    assertThrows(AppException.class, () -> finishHandover(request.getId(), qr.generateQrToken()));
    acceptHandover(request.getId());
    assertThrows(AppException.class, () -> finishHandover(request.getId(), "wrong"));
    as(an);
    assertThrows(AppException.class, () -> finishHandover(request.getId(), qr.generateQrToken()));
    assertEquals(1, attendances.count());
    assertEquals(AttendanceStatus.CHECKED_IN, attendances.findAll().get(0).getStatus());
  }

  @Test
  void handoverRechecksNewConflictsAtActualHandover() {
    var request = handoverRequest();
    acceptHandover(request.getId());
    var conflict = current();
    conflict.setUser(binh);
    assignments.saveAndFlush(conflict);
    assertThrows(AppException.class, () -> finishHandover(request.getId(), qr.generateQrToken()));
    assertEquals(1, attendances.count());
    assertEquals(AttendanceStatus.CHECKED_IN, attendances.findAll().get(0).getStatus());
  }

  @Test
  void handoverCannotReopenSenderCheckout() {
    var request = handoverRequest();
    acceptHandover(request.getId());
    var source = attendances.findAll().get(0);
    as(an);
    attendance.checkOut(CheckOutRequest.builder().latitude(new BigDecimal("21")).longitude(new BigDecimal("105")).accuracyMeters(BigDecimal.ONE).attendanceId(source.getId()).qrCode(qr.generateQrToken()).build());
    as(binh);
    assertThrows(AppException.class, () -> finishHandover(request.getId(), qr.generateQrToken()));
    assertEquals(1, attendances.count());
  }

  @Test
  void fullReplacementExecutesOnCoworkerAcceptanceWithoutAdmin() {
    var a = assign(an, morning, tomorrow());
    as(an);
    var request = approval.createReplacementRequest(CreateShiftReplacementRequest.builder()
        .shiftAssignmentId(a.getId()).replacementUserId(binh.getId()).reason("Bận").build());
    as(admin);
    assertThrows(AppException.class, () -> approval.respondToReplacementRequest(request.getId(),
        PartnerDecisionRequest.builder().accept(true).build()));
    as(binh);
    var accepted = approval.respondToReplacementRequest(request.getId(), PartnerDecisionRequest.builder().accept(true).build());
    assertEquals(RequestStatus.APPROVED, accepted.getStatus());
    assertEquals(binh.getId(), a.getUser().getId());
    assertThrows(AppException.class, () -> approval.respondToReplacementRequest(request.getId(),
        PartnerDecisionRequest.builder().accept(true).build()));
  }

  @Test
  void handoverAcrossMidnightKeepsCorrectDatesAndEndTime() {
    Clock original = (Clock) org.springframework.test.util.ReflectionTestUtils.getField(handovers, "clock");
    Clock fixed = Clock.fixed(ZonedDateTime.of(2026,11,18,1,0,0,0,ZoneId.of("Asia/Ho_Chi_Minh")).toInstant(), ZoneId.of("Asia/Ho_Chi_Minh"));
    org.springframework.test.util.ReflectionTestUtils.setField(handovers, "clock", fixed);
    try {
      var a = current();
      a.setShiftDate(LocalDate.of(2026,11,17)); a.setStartTime(LocalTime.of(18,0)); a.setEndTime(LocalTime.of(6,0));
      a.setStatus(ShiftStatus.IN_PROGRESS);
      var source = new Attendance(); source.setUser(an); source.setShiftAssignment(a); source.setShiftTemplate(morning);
      source.setWorkDate(a.getShiftDate()); source.setCheckInTime(LocalDateTime.of(2026,11,17,18,0));
      source.setHourlyRate(an.getHourlyRate()); source.setSalaryMultiplier(BigDecimal.ONE);
      attendances.saveAndFlush(source);
      as(an);
      var request = handovers.create(new HandoverRequests.Create(binh.getId(), "Bàn giao qua đêm"));
      acceptHandover(request.getId());
      var target = finishHandover(request.getId(), qr.generateQrToken());
      var next = assignments.findById(target.getShiftAssignmentId()).orElseThrow();
      assertEquals(LocalDate.of(2026,11,18), next.getShiftDate());
      assertEquals(LocalDateTime.of(2026,11,18,6,0), com.example.project_back.service.ShiftRules.end(next));
      assertEquals(0, new BigDecimal("7").compareTo(source.getTotalWorkHours()));
      assertEquals(LocalDateTime.of(2026,11,18,1,0), source.getCheckOutTime());
    } finally { org.springframework.test.util.ReflectionTestUtils.setField(handovers, "clock", original); }
  }



  String testImage() { return "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jdxkAAAAASUVORK5CYII="; }

  @Test
  void aiParseNeedsRealConfigAndDoesNotUseSampleSchedules() {
    org.mockito.Mockito.when(gemini.configured()).thenReturn(false);
    assertThrows(AppException.class,()->aiSchedules.parse(new AiScheduleService.Parse(testImage(),weekly.nextWeekStart())));
    org.mockito.Mockito.verify(gemini,org.mockito.Mockito.never()).generate(org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.anyString());
    assertEquals(0,assignments.count());
  }

  @Test
  void aiPreviewValidatesIdsAndDoesNotWriteSchedules() {
    org.mockito.Mockito.when(gemini.configured()).thenReturn(true);
    org.mockito.Mockito.when(gemini.generate(org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.anyString()))
      .thenReturn("{\"rows\":[{\"dayOffset\":0,\"userId\":"+an.getId()+",\"shiftTemplateId\":"+morning.getId()+",\"sourceText\":\"An\"},{\"dayOffset\":1,\"userId\":999999,\"shiftTemplateId\":"+morning.getId()+",\"sourceText\":\"Không rõ\"}],\"warnings\":[]}");
    var preview=aiSchedules.parse(new AiScheduleService.Parse(testImage(),weekly.nextWeekStart()));
    var rows=(java.util.List<AiScheduleService.Row>)preview.get("rows");
    assertEquals(an.getId(),rows.get(0).userId());assertNull(rows.get(1).userId());
    assertEquals(weekly.nextWeekStart().plusDays(1),rows.get(1).shiftDate());
    assertEquals(0,assignments.count());
    org.mockito.Mockito.when(gemini.generate(org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.anyString()))
      .thenReturn("{\"rows\":[{\"dayOffset\":8,\"userId\":1,\"shiftTemplateId\":1}],\"warnings\":[]}");
    assertThrows(AppException.class,()->aiSchedules.parse(new AiScheduleService.Parse(testImage(),weekly.nextWeekStart())));
  }

  @Test
  void employeeCannotInvokeAiImport() throws Exception {
    var token=jwt.generateTokenFromUser(an.getId(),an.getPhone(),an.getRole());SecurityContextHolder.clearContext();
    mvc.perform(get("/api/ai-schedules/config").header("Authorization","Bearer "+token)).andExpect(status().isForbidden());
  }

  @Test
  void randomSchedulingBalancesOnlySelectedEmployeesAndTheirRegisteredSlots() {
    var next=weekly.nextWeekStart();
    part.setIsActive(false);templates.saveAndFlush(part);
    for(var employee:List.of(an,binh)) {
      as(employee);
      for(int i=0;i<7;i++)operations.register(new Register(null,next.plusDays(i),morning.getId(),""),false);
    }
    as(admin);
    var dates=java.util.stream.IntStream.range(0,7).mapToObj(next::plusDays).toList();
    operations.auto(new Auto(dates,false,List.of(an.getId(),binh.getId()),true));
    var rows=assignments.findByShiftDateBetween(next,next.plusDays(6));
    long first=rows.stream().filter(a->a.getUser().getId().equals(an.getId())).count();
    long second=rows.stream().filter(a->a.getUser().getId().equals(binh.getId())).count();
    assertEquals(7,rows.size());
    assertTrue(Math.abs(first-second)<=1);
    assertTrue(rows.stream().allMatch(a -> a.getUser().getId().equals(an.getId()) || a.getUser().getId().equals(binh.getId())));
  }

  @Test
  void randomSchedulingHonorsAvailabilityAndDoesNotResetOutsideSelectedGroup() {
    var next=weekly.nextWeekStart();
    var protectedShift=assign(binh,morning,next);
    as(an);operations.register(new Register(null,next.plusDays(1),morning.getId(),""),false);
    as(admin);
    operations.auto(new Auto(List.of(next,next.plusDays(1)),true,List.of(an.getId()),true));
    assertEquals(ShiftStatus.SCHEDULED,protectedShift.getStatus());
    var own=assignments.findByUserIdAndShiftDateBetween(an.getId(),next,next.plusDays(6));
    assertEquals(1,own.size());assertEquals(next.plusDays(1),own.get(0).getShiftDate());
    assertEquals(morning.getId(),own.get(0).getShiftTemplate().getId());
  }

  @Test
  void bonusEndpointRejectsEmployeeAndInvalidMoney() throws Exception {
    var a=current();as(an);var check=attendance.checkIn(in(a));
    String employeeToken=jwt.generateTokenFromUser(an.getId(),an.getPhone(),an.getRole());
    String adminToken=jwt.generateTokenFromUser(admin.getId(),admin.getPhone(),admin.getRole());
    String body="{\"attendanceId\":"+check.getId()+",\"amount\":1000,\"paymentMode\":\"CASH\",\"reason\":\"Đông khách\",\"requestKey\":\"bonus-http\"}";
    SecurityContextHolder.clearContext();
    mvc.perform(post("/api/attendance-bonuses").header("Authorization","Bearer "+employeeToken).contentType("application/json").content(body)).andExpect(status().isForbidden());
    mvc.perform(post("/api/attendance-bonuses").header("Authorization","Bearer "+adminToken).contentType("application/json").content(body.replace("1000","-1"))).andExpect(status().isBadRequest());
    assertEquals(0,bonusRecords.count());
  }

  @Test
  void manualAllowanceDoesNotDuplicateMonthlyBonusOnAdjustment() {
    var a=current();as(an);var check=attendance.checkIn(in(a));as(admin);
    var month=LocalDate.now(clock).withDayOfMonth(1);
    bonuses.grant(new BonusService.Grant(check.getId(),new BigDecimal("100000"),"PAYROLL",month,"Đông khách","month-adjust"));
    payroll.adjust(new Adjustment(an.getId(),month,new BigDecimal("5000"),BigDecimal.ZERO,"Phụ cấp"));
    var row=payroll.report(month,month.withDayOfMonth(month.lengthOfMonth())).stream().filter(x->x.get("userId").equals(an.getId())).findFirst().orElseThrow();
    assertEquals(0,new BigDecimal("5000").compareTo((BigDecimal)row.get("manualAllowance")));
    assertEquals(0,new BigDecimal("105000").compareTo((BigDecimal)row.get("totalSalary")));
  }

  @Test
  void registrationOnlyNextWeekAndPrivate() {
    as(an);
    assertThrows(AppException.class, () -> operations.register(
        new Register(null, weekly.currentWeekStart().plusDays(6), morning.getId(), ""), false));
    assertThrows(AppException.class, () -> operations.register(
        new Register(null, weekly.nextWeekStart().plusWeeks(1), morning.getId(), ""), false));
    operations.register(new Register(null, weekly.nextWeekStart(), morning.getId(), ""), false);
    operations.register(new Register(null, weekly.nextWeekStart().plusDays(6), morning.getId(), ""), false);
    as(binh);
    operations.register(new Register(null, weekly.nextWeekStart(), morning.getId(), ""), false);
    as(an);
    var visible = operations.registrations(null, null, binh.getId());
    assertEquals(2, visible.size());
    assertTrue(visible.stream().allMatch(x -> x.get("userId").equals(an.getId())));
  }

  @Test
  void weeklyCleanupKeepsCurrentWeekAndAttendanceHistory() {
    var oldAssignment = current();
    as(an);
    attendance.checkIn(in(oldAssignment));
    for (LocalDate date : List.of(weekly.currentWeekStart().minusDays(1),
        weekly.currentWeekStart(), weekly.nextWeekStart())) {
      var r = new ShiftRegistration();
      r.setUserId(an.getId()); r.setShiftTemplateId(morning.getId());
      r.setShiftDate(date); r.setCreatedAt(LocalDateTime.now(clock));
      registrations.saveAndFlush(r);
    }
    long assignmentCount = assignments.count(), attendanceCount = attendances.count();
    weekly.cleanupExpired();
    assertEquals(2, registrations.count());
    assertEquals(assignmentCount, assignments.count());
    assertEquals(attendanceCount, attendances.count());
    weekly.cleanupExpired();
    assertEquals(2, registrations.count());
  }

  @Test
  void weekBoundaryUsesMondayIncludingSundayAndYearRollover() {
    assertEquals(LocalDate.of(2026, 12, 28), WeeklyRegistrationService.monday(LocalDate.of(2027, 1, 3)));
    assertEquals(LocalDate.of(2027, 1, 4), WeeklyRegistrationService.monday(LocalDate.of(2027, 1, 4)));
  }

  @Test
  void registrationUsesCurrentUser() {
    as(an);
    operations.register(new Register(binh.getId(), weekly.nextWeekStart(), morning.getId(), "Rảnh"), false);
    assertEquals(an.getId(), registrations.findAll().get(0).getUserId());
  }

  @Test
  void historicalRateAndCoefficient() {
    var a = current();
    var x = new Attendance();
    x.setUser(an);
    x.setShiftAssignment(a);
    x.setShiftTemplate(morning);
    x.setWorkDate(a.getShiftDate());
    x.setCheckInTime(LocalDateTime.now(clock).minusHours(4));
    x.setCheckOutTime(LocalDateTime.now(clock));
    x.setStatus(AttendanceStatus.COMPLETED);
    x.setTotalWorkHours(new BigDecimal("4"));
    x.setHourlyRate(new BigDecimal("30000"));
    x.setSalaryMultiplier(new BigDecimal("1.2"));
    attendances.save(x);
    an.setHourlyRate(new BigDecimal("99999"));
    var d = LocalDate.now(clock).withDayOfMonth(1);
    payroll.adjust(
        new Adjustment(an.getId(), d, new BigDecimal("10000"), new BigDecimal("5000"), "Đối soát"));
    var out =
        payroll.report(d, d.withDayOfMonth(d.lengthOfMonth())).stream()
            .filter(z -> z.get("userId").equals(an.getId()))
            .findFirst()
            .orElseThrow();
    assertEquals(new BigDecimal("149000"), out.get("totalSalary"));
  }

  @Test
  void employeeOwnPayrollOnly() {
    as(an);
    assertEquals(1, payroll.report(tomorrow(), tomorrow()).size());
  }

  @Test
  void anonymousMeIs401() throws Exception {
    SecurityContextHolder.clearContext();
    mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
  }

  @Test
  void employeeQrIs403() throws Exception {
    String t = jwt.generateTokenFromUser(an.getId(), an.getPhone(), an.getRole());
    SecurityContextHolder.clearContext();
    mvc.perform(get("/api/attendances/qr").header("Authorization", "Bearer " + t))
        .andExpect(status().isForbidden());
  }

  @Test
  void disabledTokenIs401() throws Exception {
    String t = jwt.generateTokenFromUser(an.getId(), an.getPhone(), an.getRole());
    an.setActive(false);
    SecurityContextHolder.clearContext();
    mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + t))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void cancelledAssignmentKeepsIdentityAndStaleApprovalFails() {
    var a = assign(an, morning, tomorrow());
    var z = assign(binh, morning, tomorrow().plusDays(1));
    as(an);
    var x = approval.createExchangeRequest(exchange(a, z));
    as(admin);
    schedule.deleteAssignment(a.getId());
    var replacement = assign(an, morning, tomorrow());
    assertNotEquals(a.getId(), replacement.getId());
    assertEquals(ShiftStatus.CANCELLED, assignments.findById(a.getId()).orElseThrow().getStatus());
    as(binh);
    assertThrows(AppException.class, () -> approval.respondToExchangeRequest(
        x.getId(), PartnerDecisionRequest.builder().accept(true).build()));
  }
}
