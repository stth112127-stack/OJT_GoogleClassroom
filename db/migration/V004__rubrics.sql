-- =====================================================================
-- Google Classroom clone - ordered, non-destructive migration
-- File: db/migration/V004__rubrics.sql
-- Target: MySQL 8.0
-- Scope: rubric header, criteria and per-student scores.
--
-- SAFETY
--   * New tables only (CREATE TABLE IF NOT EXISTS).
--   * Intra-rubric foreign keys use BIGINT on both sides and cascade.
-- =====================================================================

CREATE TABLE IF NOT EXISTS rubrics (
    rubric_id     BIGINT      NOT NULL AUTO_INCREMENT,
    assignment_id BIGINT      NOT NULL,
    title         VARCHAR(200) NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (rubric_id),
    UNIQUE KEY uk_rubric_assignment (assignment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS rubric_criteria (
    criterion_id BIGINT       NOT NULL AUTO_INCREMENT,
    rubric_id    BIGINT       NOT NULL,
    title        VARCHAR(200) NOT NULL,
    description  TEXT         NULL,
    max_points   INT          NULL,
    position     INT          NULL DEFAULT 0,
    PRIMARY KEY (criterion_id),
    KEY idx_rc_rubric (rubric_id),
    CONSTRAINT fk_rc_rubric FOREIGN KEY (rubric_id)
        REFERENCES rubrics (rubric_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS rubric_scores (
    score_id     BIGINT NOT NULL AUTO_INCREMENT,
    criterion_id BIGINT NOT NULL,
    student_id   BIGINT NOT NULL,
    points       INT    NULL,
    comment      TEXT   NULL,
    PRIMARY KEY (score_id),
    UNIQUE KEY uk_rubric_score (criterion_id, student_id),
    KEY idx_rs_student (student_id),
    CONSTRAINT fk_rs_criterion FOREIGN KEY (criterion_id)
        REFERENCES rubric_criteria (criterion_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- Verification
-- ---------------------------------------------------------------------
-- SHOW CREATE TABLE rubrics;
-- SHOW CREATE TABLE rubric_criteria;
-- SHOW CREATE TABLE rubric_scores;
--
-- Rollback (children first because of the foreign keys)
-- ---------------------------------------------------------------------
-- DROP TABLE IF EXISTS rubric_scores;
-- DROP TABLE IF EXISTS rubric_criteria;
-- DROP TABLE IF EXISTS rubrics;
