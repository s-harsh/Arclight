package com.architectai.interview.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class AiServiceClient {

    private final RestClient restClient;

    public AiServiceClient(RestClient aiServiceRestClient) {
        this.restClient = aiServiceRestClient;
    }

    public String generatePrompt(String difficulty) {
        AiPromptResponse response = restClient.post()
                .uri("/ai/generate-prompt")
                .body(Map.of("difficulty", difficulty == null ? "" : difficulty))
                .retrieve()
                .body(AiPromptResponse.class);
        return response == null ? "Design a scalable system." : response.prompt();
    }

    public String generateFollowUp(String prompt, List<AiTranscriptEntry> transcript, String diagramSummary) {
        AiFollowUpResponse response = restClient.post()
                .uri("/ai/follow-up")
                .body(Map.of(
                        "prompt", prompt,
                        "transcript", transcript,
                        "diagramSummary", diagramSummary == null ? "" : diagramSummary
                ))
                .retrieve()
                .body(AiFollowUpResponse.class);
        return response == null ? "What happens if your primary database goes down?" : response.question();
    }

    public AiScoreResponse score(String prompt, List<AiTranscriptEntry> transcript, String diagramSummary) {
        AiScoreResponse response = restClient.post()
                .uri("/ai/score")
                .body(Map.of(
                        "prompt", prompt,
                        "transcript", transcript,
                        "diagramSummary", diagramSummary == null ? "" : diagramSummary
                ))
                .retrieve()
                .body(AiScoreResponse.class);
        return response == null ? new AiScoreResponse(Map.of(), "Scoring unavailable.") : response;
    }
}
