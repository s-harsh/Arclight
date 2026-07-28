package com.architectai.interview.dto;

import jakarta.validation.constraints.NotBlank;

public record AnswerRequest(@NotBlank String answerText) {
}
