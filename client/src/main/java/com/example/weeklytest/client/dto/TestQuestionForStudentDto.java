package com.example.weeklytest.client.dto;

public record TestQuestionForStudentDto(
    long questionId,
    int questionOrder,
    String text,
    String optionA,
    String optionB,
    String optionC,
    String optionD,
    Difficulty difficulty
) {}

