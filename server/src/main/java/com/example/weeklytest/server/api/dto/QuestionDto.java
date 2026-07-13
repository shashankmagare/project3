package com.example.weeklytest.server.api.dto;

import com.example.weeklytest.server.entities.Difficulty;

public record QuestionDto(
    Long id,
    String text,
    String optionA,
    String optionB,
    String optionC,
    String optionD,
    String correctOption,
    Difficulty difficulty
) {}

