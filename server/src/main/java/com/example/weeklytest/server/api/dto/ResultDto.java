package com.example.weeklytest.server.api.dto;

import java.time.Instant;

public record ResultDto(
    Long resultId,
    Long weeklyTestId,
    String subjectName,
    int weekNumber,
    int score,
    int totalQuestions,
    Instant takenAt
) {}

