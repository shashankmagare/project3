package com.example.weeklytest.server.api.dto;

public record LoginResponse(
    String token,
    Long userId,
    String role
) {}

