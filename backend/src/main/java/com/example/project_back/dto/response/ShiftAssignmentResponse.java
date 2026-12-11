package com.example.project_back.dto.response;

import com.example.project_back.constant.ShiftStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftAssignmentResponse {
  private Long id;
  private Long userId;
  private String userName;
  private String userPhone;
  private String userAvatar;

  private Long shiftTemplateId;
  private String shiftCode;
  private String shiftName;
  private String shiftStartTime;
  private String shiftEndTime;
  private String shiftColor;

  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate workDate;

  private ShiftStatus status;
  private String note;
  private LocalDateTime createdAt;
}
