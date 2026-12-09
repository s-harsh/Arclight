package com.architectai.ai.service;

import com.architectai.ai.dto.ScoreResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class InterviewAiServiceScoreParsingTest {

    private static ChatClient.Builder stubBuilder() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        when(builder.build()).thenReturn(mock(ChatClient.class));
        return builder;
    }

    private final InterviewAiService service =
            new InterviewAiService(stubBuilder(), new ObjectMapper(), "claude-sonnet-5", 0.4, 1024);

    @Test
    void parsesWellFormedJsonResponse() {
        String raw = """
                {"scores": {"scalability": 70, "security": 40, "availability": 60, "reliability": 55}, "feedback": "Good use of caching, but no auth layer."}
                """;

        ScoreResponse result = service.parseScore(raw);

        assertThat(result.scores()).containsEntry("scalability", 70).containsEntry("security", 40);
        assertThat(result.feedback()).contains("caching");
    }

    @Test
    void stripsMarkdownCodeFencesBeforeParsing() {
        String raw = "```json\n{\"scores\": {\"scalability\": 80, \"security\": 50, \"availability\": 90, \"reliability\": 65}, \"feedback\": \"Solid.\"}\n```";

        ScoreResponse result = service.parseScore(raw);

        assertThat(result.scores()).containsEntry("availability", 90);
        assertThat(result.feedback()).isEqualTo("Solid.");
    }

    @Test
    void fallsBackToZeroScoresOnUnparsableResponse() {
        ScoreResponse result = service.parseScore("not json at all");

        assertThat(result.scores()).containsEntry("scalability", 0).containsEntry("security", 0);
        assertThat(result.feedback()).contains("Unable to parse");
    }
}
