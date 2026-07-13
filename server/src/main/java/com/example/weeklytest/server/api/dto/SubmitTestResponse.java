package com.example.weeklytest.server.api.dto;

import java.util.List;

public record SubmitTestResponse(
    Long weeklyTestId,
    int score,
    int totalQuestions,
    List<SubmitTestAnswerView> evaluation
) {}

