-- liquibase formatted sql

-- changeset stuck-applications:add-application-created-at
ALTER TABLE applications
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMP NOT NULL DEFAULT NOW();

CREATE INDEX IF NOT EXISTS idx_applications_status_created_at
    ON applications (status, created_at);
