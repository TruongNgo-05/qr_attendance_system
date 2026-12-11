package com.example.project_back.service;

import com.example.project_back.dto.request.ShiftTemplateRequest;
import com.example.project_back.dto.response.ShiftTemplateResponse;
import java.util.List;

public interface ShiftTemplateService {
  List<ShiftTemplateResponse> getAllShifts();

  ShiftTemplateResponse getShiftById(Long id);

  ShiftTemplateResponse createShift(ShiftTemplateRequest request);

  ShiftTemplateResponse updateShift(Long id, ShiftTemplateRequest request);

  void deleteShift(Long id);
}
