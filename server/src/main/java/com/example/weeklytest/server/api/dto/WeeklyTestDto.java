package com.example.weeklytest.server.api.dto;

public record WeeklyTestDto(
    Long id,
    Long subjectId,
    String subjectName,
    int weekNumber,
    int numQuestions
) {}

