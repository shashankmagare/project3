package com.example.weeklytest.client.dto;

public record ResultStatsDto(
    double averageScore,
    Integer highestScore,
    Integer lowestScore
) {}

