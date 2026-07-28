package com.architectai.ai.service;

import com.architectai.ai.dto.FollowUpRequest;
import com.architectai.ai.dto.GeneratePromptRequest;
import com.architectai.ai.dto.ScoreRequest;
import com.architectai.ai.dto.ScoreResponse;
import com.architectai.ai.dto.TranscriptEntry;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class InterviewAiService {

    private static final List<String> SCORE_DIMENSIONS =
            List.of("scalability", "security", "availability", "reliability");

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public InterviewAiService(ChatClient.Builder chatClientBuilder, ObjectMapper objectMapper) {
        this.chatClient = chatClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    public String generatePrompt(GeneratePromptRequest request) {
        String difficulty = (request.difficulty() == null || request.difficulty().isBlank())
                ? "medium"
                : request.difficulty();

        String system = """
                You are a senior staff engineer running a system design interview.
                Reply with exactly one short interview task in the form "Design <system>."
                No preamble, no explanation, no markdown — just the single sentence task.
                """;
        String user = "Generate a %s-difficulty system design interview prompt.".formatted(difficulty);

        return chatClient.prompt()
                .system(system)
                .user(user)
                .call()
                .content()
                .trim();
    }

    public String generateFollowUp(FollowUpRequest request) {
        String system = """
                You are a rigorous system design interviewer, similar to a Google or Meta staff interviewer.
                Given the candidate's prompt, prior Q&A, and a text summary of their current architecture diagram,
                ask exactly ONE incisive follow-up question that probes a specific weakness, edge case, or
                unaddressed concern (e.g. a single point of failure, a consistency question, a scaling bottleneck).
                Reply with ONLY the question text — no preamble, no numbering, no markdown.
                """;
        String user = buildContext(request.prompt(), request.transcript(), request.diagramSummary());

        return chatClient.prompt()
                .system(system)
                .user(user)
                .call()
                .content()
                .trim();
    }

    public ScoreResponse score(ScoreRequest request) {
        String system = """
                You are a senior staff engineer scoring a candidate's system design interview.
                Score the candidate from 0-100 on each of: scalability, security, availability, reliability.
                Respond with STRICT JSON only, no markdown code fences, matching exactly this shape:
                {"scores": {"scalability": <int>, "security": <int>, "availability": <int>, "reliability": <int>}, "feedback": "<2-4 sentence summary>"}
                """;
        String user = buildContext(request.prompt(), request.transcript(), request.diagramSummary());

        String raw = chatClient.prompt()
                .system(system)
                .user(user)
                .call()
                .content();

        return parseScore(raw);
    }

    private String buildContext(String prompt, List<TranscriptEntry> transcript, String diagramSummary) {
        StringBuilder sb = new StringBuilder();
        sb.append("Interview prompt: ").append(prompt).append("\n\n");
        sb.append("Current architecture diagram summary:\n")
                .append(diagramSummary == null || diagramSummary.isBlank() ? "(nothing drawn yet)" : diagramSummary)
                .append("\n\n");
        if (transcript != null && !transcript.isEmpty()) {
            sb.append("Prior Q&A:\n");
            for (TranscriptEntry entry : transcript) {
                sb.append("Q: ").append(entry.question()).append("\n");
                sb.append("A: ").append(entry.answer()).append("\n");
            }
        }
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    ScoreResponse parseScore(String raw) {
        String cleaned = stripCodeFences(raw);
        try {
            Map<String, Object> parsed = objectMapper.readValue(cleaned, Map.class);
            Map<String, Object> rawScores = (Map<String, Object>) parsed.getOrDefault("scores", Map.of());
            Map<String, Integer> scores = new java.util.LinkedHashMap<>();
            for (String dimension : SCORE_DIMENSIONS) {
                Object value = rawScores.get(dimension);
                scores.put(dimension, value == null ? 0 : Integer.parseInt(value.toString()));
            }
            String feedback = String.valueOf(parsed.getOrDefault("feedback", ""));
            return new ScoreResponse(scores, feedback);
        } catch (Exception e) {
            Map<String, Integer> fallback = new java.util.LinkedHashMap<>();
            SCORE_DIMENSIONS.forEach(dimension -> fallback.put(dimension, 0));
            return new ScoreResponse(fallback, "Unable to parse AI scoring response: " + raw);
        }
    }

    private String stripCodeFences(String raw) {
        String trimmed = raw.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            int lastFence = trimmed.lastIndexOf("```");
            if (firstNewline != -1 && lastFence > firstNewline) {
                return trimmed.substring(firstNewline + 1, lastFence).trim();
            }
        }
        return trimmed;
    }
}
