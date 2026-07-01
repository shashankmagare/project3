package com.example.weeklytest.client.dto;

public record GenerateWeeklyTestRequest(
    int weekNumber,
    int numQuestions,
    Integer easyCount,
    Integer mediumCount,
    Integer hardCount
) {}

