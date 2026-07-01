package com.example.weeklytest.client.session;

public class AppSession {
  private final String token;
  private final long userId;
  private final String role;
  private final String email;

  public AppSession(String token, long userId, String role, String email) {
    this.token = token;
    this.userId = userId;
    this.role = role;
    this.email = email;
  }

  public String getToken() {
    return token;
  }

  public long getUserId() {
    return userId;
  }

  public String getRole() {
    return role;
  }

  public String getEmail() {
    return email;
  }
}

