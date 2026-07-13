package com.example.weeklytest.server.api.dto;

import com.example.weeklytest.server.entities.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
    @NotBlank String name,
    @Email String email,
    @NotBlank String password,
    Role role
) {}

