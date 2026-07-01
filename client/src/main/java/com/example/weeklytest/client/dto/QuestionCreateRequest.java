package com.example.weeklytest.client.dto;

public record QuestionCreateRequest(
    String text,
    String optionA,
    String optionB,
    String optionC,
    String optionD,
    String correctOption,
    Difficulty difficulty
) {}

