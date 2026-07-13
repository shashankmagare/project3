package com.example.weeklytest.server.api.dto;

public record SubmitTestAnswerView(
    Long questionId,
    String selectedOption,
    String correctOption,
    boolean correct
) {}

