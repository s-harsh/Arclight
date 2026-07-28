package com.architectai.interview.dto;

import java.util.Map;

public record FinishInterviewResponse(Map<String, Integer> scores, String feedback) {
}
