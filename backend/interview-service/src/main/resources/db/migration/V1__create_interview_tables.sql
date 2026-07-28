CREATE TABLE IF NOT EXISTS interviews (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    prompt TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    started_at TIMESTAMP NOT NULL DEFAULT now(),
    finished_at TIMESTAMP,
    scores TEXT,
    feedback TEXT
);

CREATE INDEX IF NOT EXISTS idx_interviews_user_id ON interviews (user_id);

CREATE TABLE IF NOT EXISTS interview_messages (
    id UUID PRIMARY KEY,
    interview_id UUID NOT NULL REFERENCES interviews (id),
    role VARCHAR(20) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_interview_messages_interview_id ON interview_messages (interview_id);

CREATE TABLE IF NOT EXISTS interview_snapshots (
    id UUID PRIMARY KEY,
    interview_id UUID NOT NULL REFERENCES interviews (id),
    elements_json TEXT NOT NULL,
    diagram_summary TEXT NOT NULL,
    note TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_interview_snapshots_interview_id ON interview_snapshots (interview_id);
