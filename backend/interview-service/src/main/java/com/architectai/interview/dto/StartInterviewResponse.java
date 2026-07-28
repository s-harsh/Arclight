package com.architectai.interview.dto;

import java.time.Instant;
import java.util.UUID;

public record StartInterviewResponse(UUID interviewId, String prompt, Instant startedAt) {
}
