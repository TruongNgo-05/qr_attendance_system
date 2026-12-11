package com.example.project_back.mapper;

import com.example.project_back.dto.response.ShiftAssignmentResponse;
import com.example.project_back.entity.ShiftAssignment;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

@Component
public class ShiftAssignmentMapper {

  private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

  public ShiftAssignmentResponse toResponse(ShiftAssignment entity) {
    if (entity == null) return null;

    ShiftAssignmentResponse.ShiftAssignmentResponseBuilder builder =
        ShiftAssignmentResponse.builder()
            .id(entity.getId())
            .workDate(entity.getShiftDate())
            .status(entity.getStatus())
            .note(entity.getNote())
            .createdAt(entity.getCreatedAt());

    if (entity.getUser() != null) {
      builder
          .userId(entity.getUser().getId())
          .userName(entity.getUser().getFullName())
          .userPhone(entity.getUser().getPhone())
          .userAvatar(entity.getUser().getAvatarUrl());
    }

    if (entity.getShiftTemplate() != null) {
      builder
          .shiftTemplateId(entity.getShiftTemplate().getId())
          .shiftCode(entity.getShiftTemplate().getShiftCode())
          .shiftName(entity.getShiftTemplate().getShiftName())
          .shiftStartTime(
              entity.getShiftTemplate().getStartTime() != null
                  ? (entity.getStartTime() != null
                          ? entity.getStartTime()
                          : entity.getShiftTemplate().getStartTime())
                      .format(timeFormatter)
                  : null)
          .shiftEndTime(
              entity.getShiftTemplate().getEndTime() != null
                  ? (entity.getEndTime() != null
                          ? entity.getEndTime()
                          : entity.getShiftTemplate().getEndTime())
                      .format(timeFormatter)
                  : null)
          .shiftColor(entity.getShiftTemplate().getColor());
    }

    return builder.build();
  }
}
