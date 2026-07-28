package com.architectai.interview.client;

import java.util.Map;

public record AiScoreResponse(Map<String, Integer> scores, String feedback) {
}
