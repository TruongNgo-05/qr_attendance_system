package com.example.project_back.service;

import com.example.project_back.dto.request.CheckInRequest;
import com.example.project_back.dto.request.CheckOutRequest;
import com.example.project_back.dto.response.AttendanceQrCodeResponse;
import com.example.project_back.dto.response.AttendanceResponse;
import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {
  AttendanceQrCodeResponse generateCurrentQrCode();

  AttendanceResponse checkIn(CheckInRequest request);

  AttendanceResponse checkOut(CheckOutRequest request);

  List<AttendanceResponse> getAttendances(LocalDate fromDate, LocalDate toDate, Long userId);

  AttendanceResponse getActiveAttendance(Long userId);
}
