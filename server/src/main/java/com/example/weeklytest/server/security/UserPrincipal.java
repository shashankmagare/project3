package com.example.weeklytest.server.security;

import com.example.weeklytest.server.entities.Role;

public class UserPrincipal {
  private final Long userId;
  private final Role role;

  public UserPrincipal(Long userId, Role role) {
    this.userId = userId;
    this.role = role;
  }

  public Long getUserId() {
    return userId;
  }

  public Role getRole() {
    return role;
  }
}

