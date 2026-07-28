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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class AiController {

    private final InterviewAiService interviewAiService;

    public AiController(InterviewAiService interviewAiService) {
        this.interviewAiService = interviewAiService;
    }

    @PostMapping("/generate-prompt")
    public PromptResponse generatePrompt(@RequestBody(required = false) GeneratePromptRequest request) {
        GeneratePromptRequest safeRequest = request == null ? new GeneratePromptRequest(null) : request;
        return new PromptResponse(interviewAiService.generatePrompt(safeRequest));
    }

    @PostMapping("/follow-up")
    public FollowUpResponse followUp(@Valid @RequestBody FollowUpRequest request) {
        return new FollowUpResponse(interviewAiService.generateFollowUp(request));
    }

    @PostMapping("/score")
    public ScoreResponse score(@Valid @RequestBody ScoreRequest request) {
        return interviewAiService.score(request);
    }
}
