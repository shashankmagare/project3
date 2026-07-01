package com.example.weeklytest.client.dto;

public record RegisterRequest(
    String name,
    String email,
    String password,
    Role role
) {}

