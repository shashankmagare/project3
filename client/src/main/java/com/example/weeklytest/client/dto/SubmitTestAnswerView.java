package com.example.weeklytest.client.dto;

public record SubmitTestAnswerView(
    long questionId,
    String selectedOption,
    String correctOption,
    boolean correct
) {}

