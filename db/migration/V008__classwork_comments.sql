-- =====================================================================
-- Google Classroom clone - ordered, non-destructive migration
-- File: db/migration/V008__classwork_comments.sql
-- Target: MySQL 8.0
-- Scope: class comments and private comments on any classwork item.
--
-- SAFETY
--   * New table only (CREATE TABLE IF NOT EXISTS).
-- =====================================================================

CREATE TABLE IF NOT EXISTS classwork_comments (
    comment_id      BIGINT    NOT NULL AUTO_INCREMENT,
    assignment_id   BIGINT    NOT NULL,
    author_id       BIGINT    NOT NULL,
    content         TEXT      NOT NULL,
    private_comment BIT(1)    NULL DEFAULT b'0',
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (comment_id),
    KEY idx_cc_assignment (assignment_id),
    KEY idx_cc_author (author_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- Verification
-- ---------------------------------------------------------------------
-- SHOW CREATE TABLE classwork_comments;
--
-- Rollback
-- ---------------------------------------------------------------------
-- DROP TABLE IF EXISTS classwork_comments;
