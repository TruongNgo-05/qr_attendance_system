package com.example.project_back.service;

import com.example.project_back.dto.request.CreateShiftExchangeRequest;
import com.example.project_back.dto.request.CreateShiftReplacementRequest;
import com.example.project_back.dto.request.PartnerDecisionRequest;
import com.example.project_back.dto.response.ShiftExchangeResponse;
import com.example.project_back.dto.response.ShiftReplacementResponse;
import java.util.List;

public interface ShiftExchangeService {
  ShiftExchangeResponse createExchangeRequest(CreateShiftExchangeRequest request);

  ShiftExchangeResponse respondToExchangeRequest(Long requestId, PartnerDecisionRequest request);

  ShiftReplacementResponse createReplacementRequest(CreateShiftReplacementRequest request);

  ShiftReplacementResponse respondToReplacementRequest(
      Long requestId, PartnerDecisionRequest request);

  List<ShiftExchangeResponse> getMyExchangeRequests();

  List<ShiftReplacementResponse> getMyReplacementRequests();

  List<ShiftExchangeResponse> getAllExchangeRequests();

  List<ShiftReplacementResponse> getAllReplacementRequests();
}
