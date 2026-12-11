package com.example.project_back.mapper;

import com.example.project_back.dto.response.AttendanceResponse;
import com.example.project_back.entity.Attendance;
import org.springframework.stereotype.Component;

@Component
public class AttendanceMapper {

  public AttendanceResponse toResponse(Attendance entity) {
    if (entity == null) return null;

    AttendanceResponse.AttendanceResponseBuilder builder =
        AttendanceResponse.builder()
            .id(entity.getId())
            .workDate(entity.getWorkDate())
            .checkInTime(entity.getCheckInTime())
            .checkOutTime(entity.getCheckOutTime())
            .status(entity.getStatus())
            .lateMinutes(entity.getLateMinutes())
            .earlyLeaveMinutes(entity.getEarlyMinutes())
            .workHours(entity.getTotalWorkHours())
            .note(entity.getNotes())
            .createdAt(entity.getCreatedAt());

    if (entity.getUser() != null) {
      builder
          .userId(entity.getUser().getId())
          .userName(entity.getUser().getFullName())
          .userPhone(entity.getUser().getPhone())
          .userAvatar(entity.getUser().getAvatarUrl());
    }

    if (entity.getShiftAssignment() != null) {
      builder.shiftAssignmentId(entity.getShiftAssignment().getId());
    }

    if (entity.getShiftTemplate() != null) {
      builder
          .shiftTemplateId(entity.getShiftTemplate().getId())
          .shiftName(entity.getShiftTemplate().getShiftName())
          .shiftCode(entity.getShiftTemplate().getShiftCode());
    }

    return builder.build();
  }
}
