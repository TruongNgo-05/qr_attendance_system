package com.example.project_back.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffShiftCountResponse {
  private Long userId;
  private String userName;
  private String userPhone;
  private String userAvatar;
  private Long shiftCount;
}
