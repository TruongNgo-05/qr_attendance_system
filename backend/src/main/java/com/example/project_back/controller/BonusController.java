package com.example.project_back.controller;
import com.example.project_back.service.impl.BonusService;
import com.example.project_back.common.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
@RestController @RequestMapping("/api/attendance-bonuses") @RequiredArgsConstructor
public class BonusController {
 private final BonusService bonuses;
 @GetMapping public Object list() { return BaseResponse.ok(bonuses.list()); }
 @PostMapping @PreAuthorize("hasRole('ADMIN')") public Object grant(@Valid @RequestBody BonusService.Grant d) { return BaseResponse.ok(bonuses.grant(d)); }
}
