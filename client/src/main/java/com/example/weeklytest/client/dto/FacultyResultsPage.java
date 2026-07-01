package com.example.weeklytest.client.dto;

import java.util.List;

public record FacultyResultsPage(
    ResultStatsDto stats,
    List<FacultyResultDto> results
) {}

