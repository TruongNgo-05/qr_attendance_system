package com.example.project_back.controller.auth;

import com.example.project_back.common.BaseResponse;
import com.example.project_back.service.impl.OtpService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class OtpController {
  private final OtpService otp;

  public record Start(@NotBlank @Size(max = 254) String identifier) {}

  public record Verify(
      @NotBlank @Size(max = 254) String identifier,
      @NotBlank @Pattern(regexp = "[0-9]{6}") String otpCode) {}

  @PostMapping("/request-otp")
  Object request(@Valid @RequestBody Start d) {
    return BaseResponse.ok(otp.request(d.identifier()));
  }

  @PostMapping("/verify-otp")
  Object verify(@Valid @RequestBody Verify d) {
    return BaseResponse.ok(otp.verify(d.identifier(), d.otpCode()));
  }
}
