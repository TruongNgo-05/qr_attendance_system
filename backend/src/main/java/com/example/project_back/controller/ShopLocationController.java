package com.example.project_back.controller;
import com.example.project_back.common.BaseResponse;
import com.example.project_back.service.impl.ShopLocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
@RestController
@RequestMapping("/api/attendance-location")
@RequiredArgsConstructor
public class ShopLocationController {
  private final ShopLocationService location;
  @GetMapping public Object get() { return BaseResponse.ok(location.get()); }
  @PutMapping @PreAuthorize("hasRole('ADMIN')")
  public Object save(@RequestBody ShopLocationService.Center center) { return BaseResponse.ok(location.save(center)); }
}
