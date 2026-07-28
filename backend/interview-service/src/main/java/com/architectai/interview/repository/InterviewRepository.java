package com.architectai.interview.repository;

import com.architectai.interview.model.Interview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InterviewRepository extends JpaRepository<Interview, UUID> {

    List<Interview> findByUserIdOrderByStartedAtDesc(UUID userId);
}
