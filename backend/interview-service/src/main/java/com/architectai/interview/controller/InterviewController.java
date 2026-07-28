package com.architectai.interview.controller;

import com.architectai.interview.dto.AnswerRequest;
import com.architectai.interview.dto.FinishInterviewResponse;
import com.architectai.interview.dto.InterviewDetailResponse;
import com.architectai.interview.dto.InterviewSummaryResponse;
import com.architectai.interview.dto.SnapshotRequest;
import com.architectai.interview.dto.SnapshotResponse;
import com.architectai.interview.dto.StartInterviewResponse;
import com.architectai.interview.service.InterviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/interviews")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping
    public ResponseEntity<StartInterviewResponse> start(Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(interviewService.start(userId(authentication)));
    }

    @PostMapping("/{id}/snapshot")
    public SnapshotResponse snapshot(@PathVariable UUID id, @RequestBody SnapshotRequest request,
                                      Authentication authentication) {
        return interviewService.snapshot(id, userId(authentication), request);
    }

    @PostMapping("/{id}/answer")
    public ResponseEntity<Void> answer(@PathVariable UUID id, @Valid @RequestBody AnswerRequest request,
                                        Authentication authentication) {
        interviewService.answer(id, userId(authentication), request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/finish")
    public FinishInterviewResponse finish(@PathVariable UUID id, Authentication authentication) {
        return interviewService.finish(id, userId(authentication));
    }

    @GetMapping
    public List<InterviewSummaryResponse> list(Authentication authentication) {
        return interviewService.list(userId(authentication));
    }

    @GetMapping("/{id}")
    public InterviewDetailResponse detail(@PathVariable UUID id, Authentication authentication) {
        return interviewService.getDetail(id, userId(authentication));
    }

    private UUID userId(Authentication authentication) {
        return UUID.fromString((String) authentication.getPrincipal());
    }
}
