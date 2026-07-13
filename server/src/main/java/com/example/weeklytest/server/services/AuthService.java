package com.example.weeklytest.server.services;

import com.example.weeklytest.server.api.ApiException;
import com.example.weeklytest.server.api.dto.LoginRequest;
import com.example.weeklytest.server.api.dto.LoginResponse;
import com.example.weeklytest.server.api.dto.RegisterRequest;
import com.example.weeklytest.server.entities.Role;
import com.example.weeklytest.server.entities.UserEntity;
import com.example.weeklytest.server.repositories.UserRepository;
import com.example.weeklytest.server.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  public LoginResponse login(LoginRequest request) {
    var user = userRepository.findByEmail(request.email())
        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }

    String token = jwtService.generateToken(user.getId(), user.getRole());
    return new LoginResponse(token, user.getId(), user.getRole().name());
  }

  public void register(RegisterRequest request) {
    userRepository.findByEmail(request.email()).ifPresent(existing -> {
      throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
    });

    String hashed = passwordEncoder.encode(request.password());
    UserEntity entity = new UserEntity(request.name(), request.email(), hashed, request.role());
    userRepository.save(entity);
  }
}

