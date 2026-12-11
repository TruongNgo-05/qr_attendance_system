package com.example.project_back.service;

import com.example.project_back.dto.request.AssignShiftRequest;
import com.example.project_back.dto.request.BulkAssignShiftRequest;
import com.example.project_back.dto.response.ShiftAssignmentResponse;
import com.example.project_back.dto.response.StaffShiftCountResponse;
import java.time.LocalDate;
import java.util.List;

public interface ScheduleService {
  List<ShiftAssignmentResponse> getAssignments(LocalDate fromDate, LocalDate toDate, Long userId);

  ShiftAssignmentResponse assignShift(AssignShiftRequest request);

  List<ShiftAssignmentResponse> bulkAssign(BulkAssignShiftRequest request);

  void deleteAssignment(Long id);

  List<StaffShiftCountResponse> getWeeklyStaffShiftCounts(LocalDate date);
}
