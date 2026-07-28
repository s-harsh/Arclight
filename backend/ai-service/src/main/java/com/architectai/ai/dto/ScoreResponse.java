package com.architectai.ai.dto;

import java.util.Map;

public record ScoreResponse(Map<String, Integer> scores, String feedback) {
}
