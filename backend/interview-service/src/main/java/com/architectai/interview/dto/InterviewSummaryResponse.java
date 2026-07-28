package com.architectai.interview.dto;

import com.architectai.interview.model.InterviewStatus;

import java.time.Instant;
import java.util.UUID;

public record InterviewSummaryResponse(
        UUID id,
        String prompt,
        InterviewStatus status,
        Instant startedAt,
        Instant finishedAt
) {
}
