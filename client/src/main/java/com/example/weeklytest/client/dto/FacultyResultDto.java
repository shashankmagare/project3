package com.example.weeklytest.client.dto;

import java.time.Instant;

public record FacultyResultDto(
    long resultId,
    long studentId,
    String studentName,
    int score,
    int totalQuestions,
    Instant takenAt
) {}

