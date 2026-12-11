package com.example.project_back.mapper;

import com.example.project_back.dto.response.ShiftReplacementResponse;
import com.example.project_back.entity.ShiftReplacementRequest;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

@Component
public class ShiftReplacementMapper {

  private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

  public ShiftReplacementResponse toResponse(ShiftReplacementRequest entity) {
    if (entity == null) return null;

    ShiftReplacementResponse.ShiftReplacementResponseBuilder builder =
        ShiftReplacementResponse.builder()
            .id(entity.getId())
            .handover(entity.getHandoverAttendanceId() != null)
            .handoverAttendanceId(entity.getHandoverAttendanceId())
            .handoverAssignmentId(entity.getHandoverAssignmentId())
            .handoverResultAttendanceId(entity.getHandoverResultAttendanceId())
            .completedAt(entity.getCompletedAt())
            .replacementDate(entity.getReplacementDate())
            .startTime(entity.getStartTime())
            .endTime(entity.getEndTime())
            .shiftName(entity.getAssignment().getShiftTemplate().getName())
            .status(entity.getStatus())
            .reason(entity.getReason())
            .partnerResponseNote(entity.getPartnerResponseNote())
            .respondedAt(entity.getRespondedAt())
            .createdAt(entity.getCreatedAt());

    if (entity.getRequester() != null) {
      builder
          .requesterId(entity.getRequester().getId())
          .requesterName(entity.getRequester().getFullName())
          .requesterPhone(entity.getRequester().getPhone());
    }

    if (entity.getAssignment() != null) {
      builder.shiftAssignmentId(entity.getAssignment().getId());
      String shiftName =
          entity.getAssignment().getShiftTemplate() != null
              ? entity.getAssignment().getShiftTemplate().getShiftName()
              : "Ca";
      String dateStr =
          entity.getAssignment().getShiftDate() != null
              ? entity.getAssignment().getShiftDate().format(dateFormatter)
              : "";
      builder.shiftInfo(shiftName + " (" + dateStr + ")");
    }

    if (entity.getReplacementUser() != null) {
      builder
          .replacementUserId(entity.getReplacementUser().getId())
          .replacementUserName(entity.getReplacementUser().getFullName())
          .replacementUserPhone(entity.getReplacementUser().getPhone());
    }

    return builder.build();
  }
}
