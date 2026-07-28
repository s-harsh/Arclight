package com.architectai.interview;

import com.architectai.interview.client.AiServiceClient;
import com.architectai.interview.dto.AnswerRequest;
import com.architectai.interview.exception.ForbiddenInterviewAccessException;
import com.architectai.interview.exception.NoOpenQuestionException;
import com.architectai.interview.model.Interview;
import com.architectai.interview.model.InterviewMessage;
import com.architectai.interview.model.InterviewStatus;
import com.architectai.interview.model.MessageRole;
import com.architectai.interview.repository.InterviewMessageRepository;
import com.architectai.interview.repository.InterviewRepository;
import com.architectai.interview.repository.InterviewSnapshotRepository;
import com.architectai.interview.service.DiagramSummaryBuilder;
import com.architectai.interview.service.InterviewService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InterviewServiceTest {

    @Mock
    private InterviewRepository interviewRepository;
    @Mock
    private InterviewMessageRepository messageRepository;
    @Mock
    private InterviewSnapshotRepository snapshotRepository;
    @Mock
    private AiServiceClient aiServiceClient;

    private InterviewService interviewService;

    private final UUID ownerId = UUID.randomUUID();
    private final UUID interviewId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        interviewService = new InterviewService(
                interviewRepository, messageRepository, snapshotRepository,
                aiServiceClient, new DiagramSummaryBuilder(), new ObjectMapper());
    }

    @Test
    void answer_throwsWhenNoQuestionIsOpen() {
        Interview interview = new Interview(interviewId, ownerId, "Design WhatsApp", InterviewStatus.IN_PROGRESS, Instant.now());
        when(interviewRepository.findById(interviewId)).thenReturn(Optional.of(interview));
        when(messageRepository.findByInterviewIdOrderByCreatedAtAsc(interviewId)).thenReturn(List.of());

        assertThatThrownBy(() -> interviewService.answer(interviewId, ownerId, new AnswerRequest("some answer")))
                .isInstanceOf(NoOpenQuestionException.class);
    }

    @Test
    void answer_succeedsWhenLastMessageIsAQuestion() {
        Interview interview = new Interview(interviewId, ownerId, "Design WhatsApp", InterviewStatus.IN_PROGRESS, Instant.now());
        when(interviewRepository.findById(interviewId)).thenReturn(Optional.of(interview));
        InterviewMessage question = new InterviewMessage(UUID.randomUUID(), interviewId, MessageRole.QUESTION, "Why Redis?", Instant.now());
        when(messageRepository.findByInterviewIdOrderByCreatedAtAsc(interviewId)).thenReturn(List.of(question));

        interviewService.answer(interviewId, ownerId, new AnswerRequest("Because it's fast"));

        verify(messageRepository).save(any(InterviewMessage.class));
    }

    @Test
    void answer_throwsForbiddenWhenCallerDoesNotOwnInterview() {
        Interview interview = new Interview(interviewId, ownerId, "Design WhatsApp", InterviewStatus.IN_PROGRESS, Instant.now());
        when(interviewRepository.findById(interviewId)).thenReturn(Optional.of(interview));

        assertThatThrownBy(() -> interviewService.answer(interviewId, UUID.randomUUID(), new AnswerRequest("answer")))
                .isInstanceOf(ForbiddenInterviewAccessException.class);
    }
}
