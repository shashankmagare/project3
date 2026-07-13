package com.example.weeklytest.server.api.dto;

import jakarta.validation.constraints.Min;

public record GenerateWeeklyTestRequest(
    @Min(1) int weekNumber,
    @Min(1) int numQuestions,
    Integer easyCount,
    Integer mediumCount,
    Integer hardCount
) {}

