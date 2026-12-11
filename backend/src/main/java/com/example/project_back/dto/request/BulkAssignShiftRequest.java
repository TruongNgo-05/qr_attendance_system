package com.example.project_back.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkAssignShiftRequest {
  @NotEmpty(message = "Danh sách phân ca không được để trống")
  @Valid
  private List<AssignShiftRequest> assignments;
}
