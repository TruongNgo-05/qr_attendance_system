package com.example.project_back.mapper;

import com.example.project_back.dto.request.ShiftTemplateRequest;
import com.example.project_back.dto.response.ShiftTemplateResponse;
import com.example.project_back.entity.ShiftTemplate;
import org.springframework.stereotype.Component;

@Component
public class ShiftTemplateMapper {

  public ShiftTemplateResponse toResponse(ShiftTemplate entity) {
    if (entity == null) return null;
    return ShiftTemplateResponse.builder()
        .id(entity.getId())
        .salaryMultiplier(entity.getSalaryMultiplier())
        .shiftCode(entity.getShiftCode())
        .shiftName(entity.getShiftName())
        .startTime(entity.getStartTime())
        .endTime(entity.getEndTime())
        .requiredStaff(entity.getRequiredStaff())
        .color(entity.getColor())
        .description(entity.getDescription())
        .active(entity.getActive())
        .build();
  }

  public ShiftTemplate toEntity(ShiftTemplateRequest request) {
    if (request == null) return null;
    return ShiftTemplate.builder()
        .code(request.getShiftCode())
        .name(request.getShiftName())
        .startTime(request.getStartTime())
        .plannedEndTime(request.getEndTime())
        .defaultEmployeesRequired(
            request.getRequiredStaff() != null ? request.getRequiredStaff() : 2)
        .colorCode(request.getColor() != null ? request.getColor() : "#3B82F6")
        .description(request.getDescription())
        .salaryMultiplier(request.getSalaryMultiplier())
        .isActive(request.getActive())
        .build();
  }
}
