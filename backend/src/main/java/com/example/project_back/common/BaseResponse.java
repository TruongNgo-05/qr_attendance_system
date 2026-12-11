package com.example.project_back.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BaseResponse<T> {
  private boolean success;
  private String message;
  private T data;
  @Builder.Default private LocalDateTime timestamp = LocalDateTime.now();

  public static <T> BaseResponse<T> ok(T data) {
    return BaseResponse.<T>builder().success(true).message("Thành công").data(data).build();
  }

  public static <T> BaseResponse<T> ok(String message, T data) {
    return BaseResponse.<T>builder().success(true).message(message).data(data).build();
  }

  public static <T> BaseResponse<T> error(String message) {
    return BaseResponse.<T>builder().success(false).message(message).build();
  }

  public static <T> BaseResponse<T> success(T d) {
    return ok(d);
  }

  public static <T> BaseResponse<T> success(T d, String m) {
    return ok(m, d);
  }
}
