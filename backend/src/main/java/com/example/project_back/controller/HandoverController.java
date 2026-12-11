package com.example.project_back.controller;

import com.example.project_back.common.BaseResponse;
import com.example.project_back.dto.request.HandoverRequests;
import com.example.project_back.service.impl.HandoverService;
import com.example.project_back.service.ShiftExchangeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@org.springframework.security.access.prepost.PreAuthorize("hasRole('EMPLOYEE')")
@RestController
@RequestMapping("/api/handovers")
@RequiredArgsConstructor
public class HandoverController {
  private final HandoverService handovers;
  private final ShiftExchangeService requests;
  @PostMapping
  public Object create(@Valid @RequestBody HandoverRequests.Create d) { return BaseResponse.ok(handovers.create(d)); }
  @GetMapping
  public Object mine() { return BaseResponse.ok(requests.getMyReplacementRequests().stream().filter(x -> x.isHandover()).toList()); }
  @PostMapping("/{id}/finish")
  public Object finish(@PathVariable Long id, @Valid @RequestBody HandoverRequests.Finish d) {
    return BaseResponse.ok(handovers.finish(id, d));
  }
}
