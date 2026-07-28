package com.architectai.interview.repository;

import com.architectai.interview.model.InterviewMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InterviewMessageRepository extends JpaRepository<InterviewMessage, UUID> {

    List<InterviewMessage> findByInterviewIdOrderByCreatedAtAsc(UUID interviewId);
}
