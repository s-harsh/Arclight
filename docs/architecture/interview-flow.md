# Interview Flow (Sequence)

The candidate journey, matching what's implemented in `interview-service` and the frontend today.

```mermaid
sequenceDiagram
    actor Candidate
    participant FE as Frontend
    participant GW as gateway
    participant IV as interview-service
    participant AI as ai-service
    participant DB as Postgres

    Candidate->>FE: Click "Start New Interview"
    FE->>GW: POST /interviews (JWT)
    GW->>IV: forward (JWT re-checked)
    IV->>AI: POST /ai/generate-prompt
    AI-->>IV: { prompt: "Design WhatsApp" }
    IV->>DB: insert interviews row (IN_PROGRESS)
    IV-->>FE: { interviewId, prompt, startedAt }

    Candidate->>FE: Draws architecture on whiteboard
    Candidate->>FE: Click "Save snapshot & get next question"
    FE->>FE: summarizeElements() -> shapes[], connections[]
    FE->>GW: POST /interviews/{id}/snapshot
    GW->>IV: forward
    IV->>DB: insert interview_snapshots row
    IV->>AI: POST /ai/follow-up (prompt, transcript, diagramSummary)
    AI-->>IV: { question }
    IV->>DB: insert interview_messages row (QUESTION)
    IV-->>FE: { question }

    Candidate->>FE: Types answer, submits
    FE->>GW: POST /interviews/{id}/answer
    GW->>IV: forward
    IV->>DB: insert interview_messages row (ANSWER)
    IV-->>FE: 200 OK

    Note over Candidate,FE: Draw/snapshot/answer can repeat N times

    Candidate->>FE: Click "Finish interview"
    FE->>GW: POST /interviews/{id}/finish
    GW->>IV: forward
    IV->>AI: POST /ai/score (prompt, full transcript, last diagramSummary)
    AI-->>IV: { scores, feedback }
    IV->>DB: update interviews (FINISHED, scores, feedback)
    IV-->>FE: { scores, feedback }
    FE->>Candidate: Redirect to results page
```

## Notes on the design

- **The first question only comes after the first snapshot**, not at interview creation. This was a deliberate simplification — see `interview-service`'s `InterviewController` — but it does mean the candidate draws "blind" for round one. Worth revisiting if user testing shows it's confusing.
- **The frontend, not the backend, converts raw Excalidraw JSON into `shapes[]`/`connections[]`** (see `frontend/src/lib/diagram.ts`). `interview-service` stores the raw JSON verbatim (for future replay) but only ever sends the frontend's simplified summary to `ai-service`. This keeps `ai-service` decoupled from Excalidraw's internal element schema.
- **"Open question" tracking is implicit**: `interview-service` just checks whether the last message in the transcript has role `QUESTION` with no following `ANSWER`. There's no separate state machine for it.
