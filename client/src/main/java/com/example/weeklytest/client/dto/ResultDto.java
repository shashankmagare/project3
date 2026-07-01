package com.example.weeklytest.client.dto;

import java.time.Instant;

public record ResultDto(
    long resultId,
    long weeklyTestId,
    String subjectName,
    int weekNumber,
    int score,
    int totalQuestions,
    Instant takenAt
) {}

