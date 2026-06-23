CREATE TYPE vacancy_status AS ENUM ('DRAFT', 'OPEN', 'CLOSED', 'CANCELLED');
CREATE TYPE work_mode      AS ENUM ('REMOTE', 'ON_SITE', 'HYBRID');

CREATE TABLE vacancies (
    id           BIGSERIAL      PRIMARY KEY,
    recruiter_id BIGINT         NOT NULL REFERENCES users(id),
    title        VARCHAR(255)   NOT NULL,
    description  TEXT           NOT NULL,
    area         VARCHAR(100)   NOT NULL,
    work_mode    work_mode      NOT NULL,
    salary_min   NUMERIC(12,2),
    salary_max   NUMERIC(12,2),
    published_at DATE           NOT NULL DEFAULT CURRENT_DATE,
    status       vacancy_status NOT NULL DEFAULT 'DRAFT',
    created_at   TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP      NOT NULL DEFAULT NOW()
);
