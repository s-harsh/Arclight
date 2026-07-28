package com.architectai.interview.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "interview_snapshots")
public class InterviewSnapshot {

    @Id
    private UUID id;

    @Column(name = "interview_id", nullable = false)
    private UUID interviewId;

    @Column(name = "elements_json", nullable = false, columnDefinition = "text")
    private String elementsJson;

    @Column(name = "diagram_summary", nullable = false, columnDefinition = "text")
    private String diagramSummary;

    @Column(columnDefinition = "text")
    private String note;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected InterviewSnapshot() {
    }

    public InterviewSnapshot(UUID id, UUID interviewId, String elementsJson, String diagramSummary,
                              String note, Instant createdAt) {
        this.id = id;
        this.interviewId = interviewId;
        this.elementsJson = elementsJson;
        this.diagramSummary = diagramSummary;
        this.note = note;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getInterviewId() {
        return interviewId;
    }

    public String getElementsJson() {
        return elementsJson;
    }

    public String getDiagramSummary() {
        return diagramSummary;
    }

    public String getNote() {
        return note;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
