package com.architectai.interview.dto;

import com.architectai.interview.model.InterviewStatus;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record InterviewDetailResponse(
        UUID id,
        String prompt,
        InterviewStatus status,
        Instant startedAt,
        Instant finishedAt,
        List<MessageDto> transcript,
        Map<String, Integer> scores,
        String feedback
) {
}
