package com.example.weeklytest.server.api;

import com.example.weeklytest.server.api.dto.LoginRequest;
import com.example.weeklytest.server.api.dto.LoginResponse;
import com.example.weeklytest.server.api.dto.RegisterRequest;
import com.example.weeklytest.server.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/login")
  public LoginResponse login(@RequestBody @Valid LoginRequest request) {
    return authService.login(request);
  }

  /**
   * Simple registration for the college project.
   * In a real app, you would protect this endpoint and add email verification.
   */
  @PostMapping("/register")
  @ResponseStatus(HttpStatus.CREATED)
  public void register(@RequestBody @Valid RegisterRequest request) {
    authService.register(request);
  }
}

