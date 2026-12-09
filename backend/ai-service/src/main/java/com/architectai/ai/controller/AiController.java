package com.architectai.ai.controller;

import com.architectai.ai.dto.FollowUpRequest;
import com.architectai.ai.dto.FollowUpResponse;
import com.architectai.ai.dto.GeneratePromptRequest;
import com.architectai.ai.dto.PromptResponse;
import com.architectai.ai.dto.ScoreRequest;
import com.architectai.ai.dto.ScoreResponse;
import com.architectai.ai.service.InterviewAiService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class AiController {

    // Bring-your-own-key header: forwarded from interview-service for this single request
    // only. Never logged, never stored — see docs/adr/0006-bring-your-own-anthropic-key.md.
    private static final String ANTHROPIC_KEY_HEADER = "X-Anthropic-Api-Key";

    private final InterviewAiService interviewAiService;

    public AiController(InterviewAiService interviewAiService) {
        this.interviewAiService = interviewAiService;
    }

    @PostMapping("/generate-prompt")
    public PromptResponse generatePrompt(@RequestBody(required = false) GeneratePromptRequest request,
                                          @RequestHeader(value = ANTHROPIC_KEY_HEADER, required = false) String anthropicApiKey) {
        GeneratePromptRequest safeRequest = request == null ? new GeneratePromptRequest(null) : request;
        return new PromptResponse(interviewAiService.generatePrompt(safeRequest, anthropicApiKey));
    }

    @PostMapping("/follow-up")
    public FollowUpResponse followUp(@Valid @RequestBody FollowUpRequest request,
                                      @RequestHeader(value = ANTHROPIC_KEY_HEADER, required = false) String anthropicApiKey) {
        return new FollowUpResponse(interviewAiService.generateFollowUp(request, anthropicApiKey));
    }

    @PostMapping("/score")
    public ScoreResponse score(@Valid @RequestBody ScoreRequest request,
                                @RequestHeader(value = ANTHROPIC_KEY_HEADER, required = false) String anthropicApiKey) {
        return interviewAiService.score(request, anthropicApiKey);
    }
}
