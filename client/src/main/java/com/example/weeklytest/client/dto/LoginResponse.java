package com.example.weeklytest.client.dto;

public record LoginResponse(
    String token,
    long userId,
    String role
) {}

