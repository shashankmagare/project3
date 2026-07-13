package com.example.weeklytest.server.api.dto;

import jakarta.validation.constraints.NotBlank;

public record SubjectCreateRequest(
    @NotBlank String name
) {}

