-- FixKarachi database schema (MySQL 8).
-- The app creates this automatically on startup (DBConnection.initializeDatabase).
-- Run this file manually only if you want to create the database yourself.

CREATE DATABASE IF NOT EXISTS fixkarachi_db;
USE fixkarachi_db;

CREATE TABLE IF NOT EXISTS complaints (
    id                     INT AUTO_INCREMENT PRIMARY KEY,
    citizen_name           VARCHAR(100) NOT NULL DEFAULT 'Anonymous Karachiite',
    area                   VARCHAR(80)  NOT NULL,
    category               VARCHAR(80)  NOT NULL,
    description            TEXT,
    before_image_path      VARCHAR(255),
    after_image_path       VARCHAR(255),
    urgency_score          INT          NOT NULL DEFAULT 5,
    priority_level         VARCHAR(20)  NOT NULL DEFAULT 'MEDIUM',
    ai_summary             VARCHAR(255),
    recommended_responder  VARCHAR(100),
    status                 VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    solver_name            VARCHAR(100),
    solver_role            VARCHAR(60),
    created_at             TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    solved_at              TIMESTAMP NULL
);

CREATE INDEX idx_status_urgency ON complaints (status, urgency_score);
CREATE INDEX idx_area ON complaints (area);
