CREATE TYPE application_status AS ENUM (
    'PENDING', 'REVIEWING', 'INTERVIEW_SCHEDULED',
    'INTERVIEWED', 'OFFERED', 'HIRED', 'REJECTED', 'WITHDRAWN'
);

CREATE TABLE applications (
    id           BIGSERIAL          PRIMARY KEY,
    candidate_id BIGINT             NOT NULL REFERENCES users(id),
    vacancy_id   BIGINT             NOT NULL REFERENCES vacancies(id),
    applied_at   DATE               NOT NULL DEFAULT CURRENT_DATE,
    status       application_status NOT NULL DEFAULT 'PENDING',
    observations TEXT,
    created_at   TIMESTAMP          NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP          NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_candidate_vacancy UNIQUE (candidate_id, vacancy_id)
);
