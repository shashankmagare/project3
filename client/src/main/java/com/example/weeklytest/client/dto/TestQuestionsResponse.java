package com.example.weeklytest.client.dto;

import java.util.List;

public record TestQuestionsResponse(
    long weeklyTestId,
    long subjectId,
    String subjectName,
    int weekNumber,
    int totalQuestions,
    List<TestQuestionForStudentDto> questions
) {}

