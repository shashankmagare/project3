package com.example.weeklytest.server.security;

import com.example.weeklytest.server.api.ApiException;
import com.example.weeklytest.server.entities.Role;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthUtils {
  public UserPrincipal requirePrincipal() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Not authenticated");
    }
    return principal;
  }

  public Long currentUserId() {
    return requirePrincipal().getUserId();
  }

  public Role currentRole() {
    return requirePrincipal().getRole();
  }
}

