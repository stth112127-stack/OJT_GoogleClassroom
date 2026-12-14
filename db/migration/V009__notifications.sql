-- =====================================================================
-- Google Classroom clone - ordered, non-destructive migration
-- File: db/migration/V009__notifications.sql
-- Target: MySQL 8.0
-- Scope: internal notifications with a per-user dedupe key.
--
-- SAFETY
--   * New table only (CREATE TABLE IF NOT EXISTS).
--   * The unique (user_id, dedupe_key) key lets inserts use
--     ON DUPLICATE KEY / a pre-check to avoid duplicate alerts.
-- =====================================================================

CREATE TABLE IF NOT EXISTS notifications (
    notification_id BIGINT       NOT NULL AUTO_INCREMENT,
    user_id         BIGINT       NOT NULL,
    classroom_id    BIGINT       NULL,
    type            VARCHAR(40)  NULL,
    title           VARCHAR(200) NULL,
    message         TEXT         NULL,
    link            VARCHAR(500) NULL,
    dedupe_key      VARCHAR(200) NULL,
    read_at         DATETIME     NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (notification_id),
    UNIQUE KEY uk_notification_dedupe (user_id, dedupe_key),
    KEY idx_notification_user_read (user_id, read_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- Verification
-- ---------------------------------------------------------------------
-- SHOW CREATE TABLE notifications;
-- SELECT COUNT(*) FROM notifications WHERE read_at IS NULL;
--
-- Rollback
-- ---------------------------------------------------------------------
-- DROP TABLE IF EXISTS notifications;
