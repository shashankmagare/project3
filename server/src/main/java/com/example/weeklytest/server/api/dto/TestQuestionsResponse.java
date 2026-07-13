package com.example.weeklytest.server.api.dto;

import java.util.List;

public record TestQuestionsResponse(
    Long weeklyTestId,
    Long subjectId,
    String subjectName,
    int weekNumber,
    int totalQuestions,
    List<TestQuestionForStudentDto> questions
) {}

