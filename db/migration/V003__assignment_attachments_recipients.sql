-- =====================================================================
-- Google Classroom clone - ordered, non-destructive migration
-- File: db/migration/V003__assignment_attachments_recipients.sql
-- Target: MySQL 8.0
-- Scope: link/file attachments on classwork and optional recipient lists.
--
-- SAFETY
--   * New tables only (CREATE TABLE IF NOT EXISTS). No existing table is
--     altered and no user data is deleted.
--   * Referencing columns use BIGINT to match the Java Long ids (the
--     same convention already used by assignment_submissions). No FK to
--     the legacy INT primary keys is created, so no type mismatch can block
--     startup.
-- =====================================================================

CREATE TABLE IF NOT EXISTS assignment_attachments (
    attachment_id  BIGINT      NOT NULL AUTO_INCREMENT,
    assignment_id  BIGINT      NOT NULL,
    link_url       VARCHAR(500) NULL,
    stored_name    VARCHAR(255) NULL,
    original_name  VARCHAR(255) NULL,
    content_type   VARCHAR(150) NULL,
    file_size      BIGINT       NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (attachment_id),
    KEY idx_aa_assignment (assignment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS assignment_recipients (
    recipient_id  BIGINT NOT NULL AUTO_INCREMENT,
    assignment_id BIGINT NOT NULL,
    student_id    BIGINT NOT NULL,
    PRIMARY KEY (recipient_id),
    UNIQUE KEY uk_assignment_recipient (assignment_id, student_id),
    KEY idx_ar_student (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- Verification
-- ---------------------------------------------------------------------
-- SHOW CREATE TABLE assignment_attachments;
-- SHOW CREATE TABLE assignment_recipients;
-- SELECT COUNT(*) FROM information_schema.TABLES
--  WHERE TABLE_SCHEMA = DATABASE()
--    AND TABLE_NAME IN ('assignment_attachments','assignment_recipients');
--
-- Rollback
-- ---------------------------------------------------------------------
-- DROP TABLE IF EXISTS assignment_recipients;
-- DROP TABLE IF EXISTS assignment_attachments;
