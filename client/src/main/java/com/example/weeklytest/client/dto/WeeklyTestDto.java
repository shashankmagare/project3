package com.example.weeklytest.client.dto;

public record WeeklyTestDto(
    long id,
    long subjectId,
    String subjectName,
    int weekNumber,
    int numQuestions
) {}

