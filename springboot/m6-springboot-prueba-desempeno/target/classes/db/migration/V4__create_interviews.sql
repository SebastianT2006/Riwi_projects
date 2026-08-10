CREATE TYPE interview_type   AS ENUM ('TECHNICAL', 'HR', 'CULTURAL_FIT', 'FINAL');
CREATE TYPE interview_result AS ENUM ('PENDING', 'PASSED', 'FAILED', 'NO_SHOW');

CREATE TABLE interviews (
    id               BIGSERIAL        PRIMARY KEY,
    application_id   BIGINT           NOT NULL REFERENCES applications(id),
    interviewer_id   BIGINT           NOT NULL REFERENCES users(id),
    scheduled_date   DATE             NOT NULL,
    scheduled_time   TIME             NOT NULL,
    interview_type   interview_type   NOT NULL,
    result           interview_result NOT NULL DEFAULT 'PENDING',
    observations     TEXT,
    created_at       TIMESTAMP        NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP        NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_future_date CHECK (scheduled_date >= CURRENT_DATE)
);
