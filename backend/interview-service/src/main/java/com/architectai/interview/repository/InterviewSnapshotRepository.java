package com.architectai.interview.repository;

import com.architectai.interview.model.InterviewSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface InterviewSnapshotRepository extends JpaRepository<InterviewSnapshot, UUID> {

    Optional<InterviewSnapshot> findTopByInterviewIdOrderByCreatedAtDesc(UUID interviewId);
}
