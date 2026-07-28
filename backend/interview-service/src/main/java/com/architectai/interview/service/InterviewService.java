package com.architectai.interview.service;

import com.architectai.interview.client.AiScoreResponse;
import com.architectai.interview.client.AiServiceClient;
import com.architectai.interview.client.AiTranscriptEntry;
import com.architectai.interview.dto.AnswerRequest;
import com.architectai.interview.dto.FinishInterviewResponse;
import com.architectai.interview.dto.InterviewDetailResponse;
import com.architectai.interview.dto.InterviewSummaryResponse;
import com.architectai.interview.dto.MessageDto;
import com.architectai.interview.dto.SnapshotRequest;
import com.architectai.interview.dto.SnapshotResponse;
import com.architectai.interview.dto.StartInterviewResponse;
import com.architectai.interview.exception.ForbiddenInterviewAccessException;
import com.architectai.interview.exception.InterviewAlreadyFinishedException;
import com.architectai.interview.exception.InterviewNotFoundException;
import com.architectai.interview.exception.NoOpenQuestionException;
import com.architectai.interview.model.Interview;
import com.architectai.interview.model.InterviewMessage;
import com.architectai.interview.model.InterviewSnapshot;
import com.architectai.interview.model.InterviewStatus;
import com.architectai.interview.model.MessageRole;
import com.architectai.interview.repository.InterviewMessageRepository;
import com.architectai.interview.repository.InterviewRepository;
import com.architectai.interview.repository.InterviewSnapshotRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final InterviewMessageRepository messageRepository;
    private final InterviewSnapshotRepository snapshotRepository;
    private final AiServiceClient aiServiceClient;
    private final DiagramSummaryBuilder diagramSummaryBuilder;
    private final ObjectMapper objectMapper;

    public InterviewService(InterviewRepository interviewRepository,
                             InterviewMessageRepository messageRepository,
                             InterviewSnapshotRepository snapshotRepository,
                             AiServiceClient aiServiceClient,
                             DiagramSummaryBuilder diagramSummaryBuilder,
                             ObjectMapper objectMapper) {
        this.interviewRepository = interviewRepository;
        this.messageRepository = messageRepository;
        this.snapshotRepository = snapshotRepository;
        this.aiServiceClient = aiServiceClient;
        this.diagramSummaryBuilder = diagramSummaryBuilder;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public StartInterviewResponse start(UUID userId) {
        String prompt = aiServiceClient.generatePrompt("medium");
        Interview interview = new Interview(UUID.randomUUID(), userId, prompt, InterviewStatus.IN_PROGRESS, Instant.now());
        interviewRepository.save(interview);
        return new StartInterviewResponse(interview.getId(), interview.getPrompt(), interview.getStartedAt());
    }

    @Transactional
    public SnapshotResponse snapshot(UUID interviewId, UUID userId, SnapshotRequest request) {
        Interview interview = loadOwnedInterview(interviewId, userId);
        if (interview.getStatus() == InterviewStatus.FINISHED) {
            throw new InterviewAlreadyFinishedException();
        }

        String diagramSummary = diagramSummaryBuilder.build(request.shapes(), request.connections());
        String elementsJson = writeJson(request.excalidrawElements());

        InterviewSnapshot snapshot = new InterviewSnapshot(
                UUID.randomUUID(), interviewId, elementsJson, diagramSummary, request.note(), Instant.now());
        snapshotRepository.save(snapshot);

        List<AiTranscriptEntry> transcript = buildTranscriptEntries(interviewId);
        String question = aiServiceClient.generateFollowUp(interview.getPrompt(), transcript, diagramSummary);

        messageRepository.save(new InterviewMessage(
                UUID.randomUUID(), interviewId, MessageRole.QUESTION, question, Instant.now()));

        return new SnapshotResponse(question);
    }

    @Transactional
    public void answer(UUID interviewId, UUID userId, AnswerRequest request) {
        Interview interview = loadOwnedInterview(interviewId, userId);
        if (interview.getStatus() == InterviewStatus.FINISHED) {
            throw new InterviewAlreadyFinishedException();
        }

        List<InterviewMessage> messages = messageRepository.findByInterviewIdOrderByCreatedAtAsc(interviewId);
        if (messages.isEmpty() || messages.get(messages.size() - 1).getRole() != MessageRole.QUESTION) {
            throw new NoOpenQuestionException();
        }

        messageRepository.save(new InterviewMessage(
                UUID.randomUUID(), interviewId, MessageRole.ANSWER, request.answerText(), Instant.now()));
    }

    @Transactional
    public FinishInterviewResponse finish(UUID interviewId, UUID userId) {
        Interview interview = loadOwnedInterview(interviewId, userId);
        if (interview.getStatus() == InterviewStatus.FINISHED) {
            throw new InterviewAlreadyFinishedException();
        }

        List<AiTranscriptEntry> transcript = buildTranscriptEntries(interviewId);
        String diagramSummary = snapshotRepository.findTopByInterviewIdOrderByCreatedAtDesc(interviewId)
                .map(InterviewSnapshot::getDiagramSummary)
                .orElse("(nothing drawn yet)");

        AiScoreResponse scoreResponse = aiServiceClient.score(interview.getPrompt(), transcript, diagramSummary);

        interview.setStatus(InterviewStatus.FINISHED);
        interview.setFinishedAt(Instant.now());
        interview.setScores(writeJson(scoreResponse.scores()));
        interview.setFeedback(scoreResponse.feedback());
        interviewRepository.save(interview);

        return new FinishInterviewResponse(scoreResponse.scores(), scoreResponse.feedback());
    }

    @Transactional(readOnly = true)
    public List<InterviewSummaryResponse> list(UUID userId) {
        return interviewRepository.findByUserIdOrderByStartedAtDesc(userId).stream()
                .map(i -> new InterviewSummaryResponse(i.getId(), i.getPrompt(), i.getStatus(), i.getStartedAt(), i.getFinishedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public InterviewDetailResponse getDetail(UUID interviewId, UUID userId) {
        Interview interview = loadOwnedInterview(interviewId, userId);
        List<MessageDto> transcript = messageRepository.findByInterviewIdOrderByCreatedAtAsc(interviewId).stream()
                .map(m -> new MessageDto(m.getRole().name(), m.getContent(), m.getCreatedAt()))
                .toList();
        Map<String, Integer> scores = readScores(interview.getScores());
        return new InterviewDetailResponse(
                interview.getId(), interview.getPrompt(), interview.getStatus(),
                interview.getStartedAt(), interview.getFinishedAt(), transcript, scores, interview.getFeedback());
    }

    private Interview loadOwnedInterview(UUID interviewId, UUID userId) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new InterviewNotFoundException(interviewId));
        if (!interview.getUserId().equals(userId)) {
            throw new ForbiddenInterviewAccessException();
        }
        return interview;
    }

    private List<AiTranscriptEntry> buildTranscriptEntries(UUID interviewId) {
        List<InterviewMessage> messages = messageRepository.findByInterviewIdOrderByCreatedAtAsc(interviewId);
        List<AiTranscriptEntry> entries = new ArrayList<>();
        String pendingQuestion = null;
        for (InterviewMessage message : messages) {
            if (message.getRole() == MessageRole.QUESTION) {
                pendingQuestion = message.getContent();
            } else if (message.getRole() == MessageRole.ANSWER && pendingQuestion != null) {
                entries.add(new AiTranscriptEntry(pendingQuestion, message.getContent()));
                pendingQuestion = null;
            }
        }
        return entries;
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize value to JSON", e);
        }
    }

    private Map<String, Integer> readScores(String scoresJson) {
        if (scoresJson == null || scoresJson.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(scoresJson, new TypeReference<Map<String, Integer>>() {
            });
        } catch (JsonProcessingException e) {
            return Map.of();
        }
    }
}
