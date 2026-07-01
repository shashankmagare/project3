package com.example.weeklytest.client.dto;

import java.util.List;

public record SubmitTestRequest(
    List<SubmitAnswersItem> answers
) {}

