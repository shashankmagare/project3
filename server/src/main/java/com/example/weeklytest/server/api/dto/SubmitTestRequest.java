package com.example.weeklytest.server.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record SubmitTestRequest(
    @Valid
    @NotEmpty
    List<SubmitAnswersItem> answers
) {}

