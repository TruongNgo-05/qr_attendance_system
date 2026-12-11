package com.example.project_back.dto.response;

import com.example.project_back.constant.AttendanceStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceResponse {
  private Long id;
  private Long shiftTemplateId;
  private Long userId;
  private String userName;
  private String userPhone;
  private String userAvatar;

  private Long shiftAssignmentId;
  private String shiftName;
  private String shiftCode;
  private LocalDate workDate;

  private LocalDateTime checkInTime;

  private LocalDateTime checkOutTime;

  private AttendanceStatus status;
  private Integer lateMinutes;
  private Integer earlyLeaveMinutes;
  private BigDecimal workHours;
  private String note;
  private LocalDateTime createdAt;
}
