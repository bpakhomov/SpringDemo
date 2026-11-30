-- liquibase formatted sql

-- changeset butt:1781170409620-1 splitStatements:false
ALTER TABLE files ADD filename VARCHAR(255);

