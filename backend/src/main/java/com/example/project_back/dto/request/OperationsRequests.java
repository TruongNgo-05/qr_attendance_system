package com.example.project_back.dto.request;

import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class OperationsRequests {
  public record Leave(@NotNull Long assignmentId, @NotBlank @Size(max = 1000) String reason) {}

  public record Decision(boolean approve) {}

  public record Adjustment(
      @NotNull Long userId,
      @NotNull LocalDate month,
      @NotNull @DecimalMin("0") @DecimalMax("1000000000") BigDecimal allowance,
      @NotNull @DecimalMin("0") @DecimalMax("1000000000") BigDecimal deduction,
      @Size(max = 1000) String notes) {}

  public record Register(
      Long userId,
      @NotNull LocalDate shiftDate,
      @NotNull Long shiftTemplateId,
      @Size(max = 255) String note) {}

  public record Auto(@NotEmpty @Size(max = 7) List<LocalDate> weekDates, boolean resetExisting,
      @Size(max=500) List<Long> employeeIds, Boolean registeredOnly) {}

  public record Bulk(
      @NotNull @Size(max = 7) List<LocalDate> weekDates,
      @NotNull @Size(max = 500) List<Register> schedulesToSave,
      boolean clearExisting) {}

  public record AdjustTime(
      @NotNull LocalDateTime newCheckIn,
      @NotNull LocalDateTime newCheckOut,
      @NotBlank @Size(max = 1000) String reason) {}
}
