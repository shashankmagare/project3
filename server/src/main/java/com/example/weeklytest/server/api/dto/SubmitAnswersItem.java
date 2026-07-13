package com.example.weeklytest.server.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record SubmitAnswersItem(
    @NotNull Long questionId,
    @NotNull
    @Pattern(regexp = "A|B|C|D")
    String selectedOption
) {}

