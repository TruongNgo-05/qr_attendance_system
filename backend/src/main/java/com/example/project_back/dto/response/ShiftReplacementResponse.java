package com.example.project_back.dto.response;

import com.example.project_back.constant.RequestStatus;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftReplacementResponse {
  private Long id;
  private boolean handover;
  private Long handoverAttendanceId;
  private Long handoverAssignmentId;
  private Long handoverResultAttendanceId;
  private LocalDateTime completedAt;
  private java.time.LocalDate replacementDate;
  private java.time.LocalTime startTime;
  private java.time.LocalTime endTime;
  private String shiftName;

  private Long requesterId;
  private String requesterName;
  private String requesterPhone;

  private Long shiftAssignmentId;
  private String shiftInfo;

  private Long replacementUserId;
  private String replacementUserName;
  private String replacementUserPhone;

  private RequestStatus status;
  private String reason;
  private String partnerResponseNote;

  private LocalDateTime respondedAt;

  private LocalDateTime createdAt;
}
