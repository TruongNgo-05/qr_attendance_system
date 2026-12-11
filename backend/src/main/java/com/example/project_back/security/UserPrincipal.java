package com.example.project_back.security;

import com.example.project_back.entity.User;
import java.util.Collection;
import java.util.Collections;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Data
@Builder
@AllArgsConstructor
public class UserPrincipal implements UserDetails {
  private Long id;
  private String phone;
  private String fullName;
  private String password;
  private boolean active;
  private Collection<? extends GrantedAuthority> authorities;

  public static UserPrincipal create(User user) {
    String roleStr = user.getRole() != null ? user.getRole() : "EMPLOYEE";
    SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + roleStr);
    return UserPrincipal.builder()
        .id(user.getId())
        .phone(user.getPhoneNumber())
        .fullName(user.getFullName())
        .password(user.getPassword())
        .active(Boolean.TRUE.equals(user.getIsActive()) && user.getDeletedAt() == null)
        .authorities(Collections.singletonList(authority))
        .build();
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return authorities;
  }

  @Override
  public String getPassword() {
    return password;
  }

  @Override
  public String getUsername() {
    return phone;
  }

  @Override
  public boolean isAccountNonExpired() {
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return true;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }

  @Override
  public boolean isEnabled() {
    return active;
  }
}
