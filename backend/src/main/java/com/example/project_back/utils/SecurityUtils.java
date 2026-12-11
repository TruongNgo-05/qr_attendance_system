package com.example.project_back.utils;

import com.example.project_back.exception.AppException;
import com.example.project_back.exception.ErrorCode;
import com.example.project_back.security.UserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

  private SecurityUtils() {}

  public static UserPrincipal getCurrentUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null
        || !authentication.isAuthenticated()
        || !(authentication.getPrincipal() instanceof UserPrincipal)) {
      throw new AppException(ErrorCode.UNAUTHORIZED, "Người dùng chưa đăng nhập");
    }
    return (UserPrincipal) authentication.getPrincipal();
  }

  public static Long getCurrentUserId() {
    return getCurrentUser().getId();
  }

  public static String getCurrentUserPhone() {
    return getCurrentUser().getPhone();
  }

  public static boolean hasRole(String role) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null) return false;
    return authentication.getAuthorities().stream()
        .anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
  }

  public static boolean isManagement() {
    return hasRole("ADMIN");
  }
}
