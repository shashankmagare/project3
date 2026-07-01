package com.example.weeklytest.client.dto;

public record SubmitAnswersItem(
    long questionId,
    String selectedOption
) {}

