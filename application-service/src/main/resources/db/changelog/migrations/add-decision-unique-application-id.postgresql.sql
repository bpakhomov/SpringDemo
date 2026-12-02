-- liquibase formatted sql

-- changeset decisions:add-unique-application-id
CREATE UNIQUE INDEX IF NOT EXISTS uq_decisions_application
    ON decisions (application_id);
