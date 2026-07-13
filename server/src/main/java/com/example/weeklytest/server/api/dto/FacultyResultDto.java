package com.example.weeklytest.server.api.dto;

import java.time.Instant;

public record FacultyResultDto(
    Long resultId,
    Long studentId,
    String studentName,
    int score,
    int totalQuestions,
    Instant takenAt
) {}

