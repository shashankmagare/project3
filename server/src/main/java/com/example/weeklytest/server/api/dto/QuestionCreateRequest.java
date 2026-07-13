package com.example.weeklytest.server.api.dto;

import com.example.weeklytest.server.entities.Difficulty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record QuestionCreateRequest(
    @NotBlank String text,
    @NotBlank String optionA,
    @NotBlank String optionB,
    @NotBlank String optionC,
    @NotBlank String optionD,
    @NotBlank
    @Pattern(regexp = "A|B|C|D")
    String correctOption,
    Difficulty difficulty
) {}

