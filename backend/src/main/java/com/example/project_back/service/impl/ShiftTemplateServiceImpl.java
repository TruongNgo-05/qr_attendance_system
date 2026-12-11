package com.example.project_back.service.impl;

import com.example.project_back.dto.request.ShiftTemplateRequest;
import com.example.project_back.dto.response.ShiftTemplateResponse;
import com.example.project_back.entity.ShiftTemplate;
import com.example.project_back.exception.AppException;
import com.example.project_back.exception.ErrorCode;
import com.example.project_back.exception.ResourceNotFoundException;
import com.example.project_back.mapper.ShiftTemplateMapper;
import com.example.project_back.repository.ShiftTemplateRepository;
import com.example.project_back.service.ShiftTemplateService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ShiftTemplateServiceImpl implements ShiftTemplateService {

  private final ShiftTemplateRepository shiftTemplateRepository;
  private final ShiftTemplateMapper shiftTemplateMapper;

  @Override
  @Transactional(readOnly = true)
  public List<ShiftTemplateResponse> getAllShifts() {
    return shiftTemplateRepository.findAll().stream()
        .map(shiftTemplateMapper::toResponse)
        .collect(Collectors.toList());
  }

  @Override
  @Transactional(readOnly = true)
  public ShiftTemplateResponse getShiftById(Long id) {
    ShiftTemplate shift =
        shiftTemplateRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("ShiftTemplate", "id", id));
    return shiftTemplateMapper.toResponse(shift);
  }

  @Override
  @Transactional
  public ShiftTemplateResponse createShift(ShiftTemplateRequest request) {
    if (shiftTemplateRepository.findByShiftCode(request.getShiftCode()).isPresent()) {
      throw new AppException(
          ErrorCode.BAD_REQUEST, "Mã ca làm việc đã tồn tại: " + request.getShiftCode());
    }

    if (request.getStartTime().equals(request.getEndTime()))
      throw new AppException(ErrorCode.BAD_REQUEST, "Giờ đầu/cuối phải khác nhau.");
    ShiftTemplate shiftTemplate = shiftTemplateMapper.toEntity(request);
    return shiftTemplateMapper.toResponse(shiftTemplateRepository.save(shiftTemplate));
  }

  @Override
  @Transactional
  public ShiftTemplateResponse updateShift(Long id, ShiftTemplateRequest request) {
    ShiftTemplate shift =
        shiftTemplateRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("ShiftTemplate", "id", id));

    if (request.getStartTime().equals(request.getEndTime()))
      throw new AppException(ErrorCode.BAD_REQUEST);
    shift.setSalaryMultiplier(request.getSalaryMultiplier());
    shift.setActive(request.getActive());
    shift.setShiftName(request.getShiftName());
    shift.setStartTime(request.getStartTime());
    shift.setEndTime(request.getEndTime());
    if (request.getRequiredStaff() != null) {
      shift.setRequiredStaff(request.getRequiredStaff());
    }
    if (request.getColor() != null) {
      shift.setColor(request.getColor());
    }
    shift.setDescription(request.getDescription());

    return shiftTemplateMapper.toResponse(shiftTemplateRepository.save(shift));
  }

  @Override
  @Transactional
  public void deleteShift(Long id) {
    ShiftTemplate shift =
        shiftTemplateRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("ShiftTemplate", "id", id));
    shift.setActive(false);
    shiftTemplateRepository.save(shift);
  }
}
