package com.architectai.ai.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record FollowUpRequest(
        @NotBlank String prompt,
        List<TranscriptEntry> transcript,
        String diagramSummary
) {
}
