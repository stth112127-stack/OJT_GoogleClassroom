-- =====================================================================
-- Google Classroom clone - ordered, non-destructive migration
-- File: db/migration/V006__quizzes.sql
-- Target: MySQL 8.0
-- Scope: internal quiz questions, options, one attempt per student and
--        per-question answers with auto/manual grading fields.
--
-- SAFETY
--   * New tables only (CREATE TABLE IF NOT EXISTS).
--   * quiz_attempts has a unique (assignment_id, student_id) key so a
--     student cannot create two attempts; quiz_answers link to the
--     attempt/question with BIGINT foreign keys.
-- =====================================================================

CREATE TABLE IF NOT EXISTS quiz_questions (
    question_id   BIGINT       NOT NULL AUTO_INCREMENT,
    assignment_id BIGINT       NOT NULL,
    question_text TEXT         NOT NULL,
    question_type VARCHAR(30)  NULL DEFAULT 'MULTIPLE_CHOICE',
    points        INT          NULL DEFAULT 1,
    position      INT          NULL DEFAULT 0,
    correct_answer TEXT        NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (question_id),
    KEY idx_qq_assignment (assignment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS quiz_options (
    option_id   BIGINT NOT NULL AUTO_INCREMENT,
    question_id BIGINT NOT NULL,
    option_text TEXT   NOT NULL,
    correct     BIT(1) NULL DEFAULT b'0',
    position    INT    NULL DEFAULT 0,
    PRIMARY KEY (option_id),
    KEY idx_qo_question (question_id),
    CONSTRAINT fk_qo_question FOREIGN KEY (question_id)
        REFERENCES quiz_questions (question_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS quiz_attempts (
    attempt_id    BIGINT    NOT NULL AUTO_INCREMENT,
    assignment_id BIGINT    NOT NULL,
    student_id    BIGINT    NOT NULL,
    started_at    DATETIME  NULL,
    submitted_at  DATETIME  NULL,
    score         INT       NULL,
    status        VARCHAR(20) NULL DEFAULT 'IN_PROGRESS',
    returned      BIT(1)    NULL DEFAULT b'0',
    PRIMARY KEY (attempt_id),
    UNIQUE KEY uk_quiz_attempt_student (assignment_id, student_id),
    KEY idx_qa_student (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS quiz_answers (
    answer_id          BIGINT NOT NULL AUTO_INCREMENT,
    attempt_id         BIGINT NOT NULL,
    question_id        BIGINT NOT NULL,
    selected_option_id BIGINT NULL,
    answer_text        TEXT   NULL,
    correct            BIT(1) NULL DEFAULT b'0',
    awarded_points     INT    NULL,
    feedback           TEXT   NULL,
    PRIMARY KEY (answer_id),
    KEY idx_qans_attempt (attempt_id),
    KEY idx_qans_question (question_id),
    CONSTRAINT fk_qans_attempt FOREIGN KEY (attempt_id)
        REFERENCES quiz_attempts (attempt_id) ON DELETE CASCADE,
    CONSTRAINT fk_qans_question FOREIGN KEY (question_id)
        REFERENCES quiz_questions (question_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- Verification
-- ---------------------------------------------------------------------
-- SELECT COUNT(*) FROM information_schema.TABLES
--  WHERE TABLE_SCHEMA = DATABASE()
--    AND TABLE_NAME IN ('quiz_questions','quiz_options','quiz_attempts','quiz_answers');
-- SHOW CREATE TABLE quiz_attempts;   -- confirm uk_quiz_attempt_student
--
-- Rollback (children first because of foreign keys)
-- ---------------------------------------------------------------------
-- DROP TABLE IF EXISTS quiz_answers;
-- DROP TABLE IF EXISTS quiz_attempts;
-- DROP TABLE IF EXISTS quiz_options;
-- DROP TABLE IF EXISTS quiz_questions;
