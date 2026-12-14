-- =====================================================================
-- Google Classroom clone - ordered, non-destructive migration
-- File: db/migration/V007__questions.sql
-- Target: MySQL 8.0
-- Scope: short-answer / multiple-choice Question posts and one response
--        per student.
--
-- SAFETY
--   * New tables only (CREATE TABLE IF NOT EXISTS).
--   * question_responses has a unique (assignment_id, student_id) key so
--     a student cannot create duplicate responses.
-- =====================================================================

CREATE TABLE IF NOT EXISTS question_options (
    option_id     BIGINT NOT NULL AUTO_INCREMENT,
    assignment_id BIGINT NOT NULL,
    option_text   TEXT   NOT NULL,
    position      INT    NULL DEFAULT 0,
    PRIMARY KEY (option_id),
    KEY idx_qopt_assignment (assignment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS question_responses (
    response_id   BIGINT NOT NULL AUTO_INCREMENT,
    assignment_id BIGINT NOT NULL,
    student_id    BIGINT NOT NULL,
    response_text TEXT   NULL,
    option_id     BIGINT NULL,
    grade         INT    NULL,
    feedback      TEXT   NULL,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME NULL,
    PRIMARY KEY (response_id),
    UNIQUE KEY uk_question_response_student (assignment_id, student_id),
    KEY idx_qr_student (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- Verification
-- ---------------------------------------------------------------------
-- SHOW CREATE TABLE question_options;
-- SHOW CREATE TABLE question_responses;
--
-- Rollback
-- ---------------------------------------------------------------------
-- DROP TABLE IF EXISTS question_responses;
-- DROP TABLE IF EXISTS question_options;
