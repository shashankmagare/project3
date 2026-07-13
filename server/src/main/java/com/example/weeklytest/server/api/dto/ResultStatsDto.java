package com.example.weeklytest.server.api.dto;

public record ResultStatsDto(
    double averageScore,
    Integer highestScore,
    Integer lowestScore
) {}

