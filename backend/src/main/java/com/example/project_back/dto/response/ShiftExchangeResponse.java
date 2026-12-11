package com.example.project_back.dto.response;

import com.example.project_back.constant.RequestStatus;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftExchangeResponse {
  private Long id;

  private Long requesterId;
  private String requesterName;
  private String requesterPhone;

  private Long requesterShiftId;
  private String requesterShiftInfo;

  private Long targetUserId;
  private String targetUserName;
  private String targetUserPhone;

  private Long targetShiftId;
  private String targetShiftInfo;

  private RequestStatus status;
  private String reason;
  private String partnerResponseNote;

  private LocalDateTime respondedAt;

  private LocalDateTime createdAt;
}
