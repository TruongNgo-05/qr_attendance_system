package com.example.project_back.mapper;

import com.example.project_back.dto.response.ShiftExchangeResponse;
import com.example.project_back.entity.ShiftExchangeRequest;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

@Component
public class ShiftExchangeMapper {

  private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

  public ShiftExchangeResponse toResponse(ShiftExchangeRequest entity) {
    if (entity == null) return null;

    ShiftExchangeResponse.ShiftExchangeResponseBuilder builder =
        ShiftExchangeResponse.builder()
            .id(entity.getId())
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

    if (entity.getRequesterAssignment() != null) {
      builder.requesterShiftId(entity.getRequesterAssignment().getId());
      String shiftName =
          entity.getRequesterAssignment().getShiftTemplate() != null
              ? entity.getRequesterAssignment().getShiftTemplate().getShiftName()
              : "Ca";
      String dateStr =
          entity.getRequesterAssignment().getShiftDate() != null
              ? entity.getRequesterAssignment().getShiftDate().format(dateFormatter)
              : "";
      builder.requesterShiftInfo(shiftName + " (" + dateStr + ")");
    }

    if (entity.getTargetEmployee() != null) {
      builder
          .targetUserId(entity.getTargetEmployee().getId())
          .targetUserName(entity.getTargetEmployee().getFullName())
          .targetUserPhone(entity.getTargetEmployee().getPhone());
    }

    if (entity.getTargetAssignment() != null) {
      builder.targetShiftId(entity.getTargetAssignment().getId());
      String shiftName =
          entity.getTargetAssignment().getShiftTemplate() != null
              ? entity.getTargetAssignment().getShiftTemplate().getShiftName()
              : "Ca";
      String dateStr =
          entity.getTargetAssignment().getShiftDate() != null
              ? entity.getTargetAssignment().getShiftDate().format(dateFormatter)
              : "";
      builder.targetShiftInfo(shiftName + " (" + dateStr + ")");
    }

    return builder.build();
  }
}
