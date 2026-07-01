package com.example.weeklytest.client.dto;

import java.util.List;

public record SubmitTestResponse(
    long weeklyTestId,
    int score,
    int totalQuestions,
    List<SubmitTestAnswerView> evaluation
) {}

