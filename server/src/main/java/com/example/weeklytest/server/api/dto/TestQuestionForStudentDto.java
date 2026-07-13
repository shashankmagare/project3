package com.example.weeklytest.server.api.dto;

import com.example.weeklytest.server.entities.Difficulty;

public record TestQuestionForStudentDto(
    Long questionId,
    int questionOrder,
    String text,
    String optionA,
    String optionB,
    String optionC,
    String optionD,
    Difficulty difficulty
) {}

