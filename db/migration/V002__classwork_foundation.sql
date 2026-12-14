-- =====================================================================
-- Google Classroom clone - ordered, non-destructive migration
-- File: db/migration/V002__classwork_foundation.sql
-- Target: MySQL 8.0
-- Scope: turns the legacy `assignments` table into the shared classwork
--        store used by Assignment / Quiz assignment / Question.
--
-- SAFETY
--   * Additive only: no DROP / TRUNCATE / DELETE of user data.
--   * Re-runnable: guarded against information_schema.
--   * Existing rows are backfilled as published ASSIGNMENT records and
--     their legacy topic name is linked to topics.topic_id when possible.
-- =====================================================================

DELIMITER $$
DROP PROCEDURE IF EXISTS gc_add_column$$
CREATE PROCEDURE gc_add_column(IN p_table VARCHAR(64), IN p_column VARCHAR(64), IN p_definition TEXT)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = p_table
          AND COLUMN_NAME = p_column
    ) THEN
        SET @gc_ddl = CONCAT('ALTER TABLE `', p_table, '` ADD COLUMN `', p_column, '` ', p_definition);
        PREPARE gc_stmt FROM @gc_ddl;
        EXECUTE gc_stmt;
        DEALLOCATE PREPARE gc_stmt;
    END IF;
END$$

DROP PROCEDURE IF EXISTS gc_add_index$$
CREATE PROCEDURE gc_add_index(IN p_table VARCHAR(64), IN p_index VARCHAR(64), IN p_definition TEXT)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = p_table
          AND INDEX_NAME = p_index
    ) THEN
        SET @gc_ddl = CONCAT('ALTER TABLE `', p_table, '` ADD ', p_definition);
        PREPARE gc_stmt FROM @gc_ddl;
        EXECUTE gc_stmt;
        DEALLOCATE PREPARE gc_stmt;
    END IF;
END$$
DELIMITER ;

-- Discriminator + lifecycle ------------------------------------------------
CALL gc_add_column('assignments', 'classwork_type',       'VARCHAR(20) NOT NULL DEFAULT ''ASSIGNMENT''');
CALL gc_add_column('assignments', 'status',               'VARCHAR(20) NOT NULL DEFAULT ''PUBLISHED''');
CALL gc_add_column('assignments', 'topic_id',             'BIGINT NULL');
CALL gc_add_column('assignments', 'scheduled_at',         'DATETIME NULL');
CALL gc_add_column('assignments', 'published_at',         'DATETIME NULL');
CALL gc_add_column('assignments', 'allow_late',           'BIT(1) NULL DEFAULT b''1''');
CALL gc_add_column('assignments', 'allow_edit_answers',   'BIT(1) NULL DEFAULT b''1''');
CALL gc_add_column('assignments', 'allow_peer_reply',     'BIT(1) NULL DEFAULT b''0''');
CALL gc_add_column('assignments', 'show_class_summary',   'BIT(1) NULL DEFAULT b''0''');
CALL gc_add_column('assignments', 'updated_at',           'DATETIME NULL');

-- Backfill legacy rows -----------------------------------------------------
UPDATE assignments SET classwork_type = 'ASSIGNMENT'
 WHERE classwork_type IS NULL OR classwork_type = '';
UPDATE assignments SET status = 'PUBLISHED'
 WHERE status IS NULL OR status = '';
UPDATE assignments SET published_at = created_at
 WHERE status = 'PUBLISHED' AND published_at IS NULL;

-- Link the legacy topic name to the matching topics row (same classroom).
UPDATE assignments a
  JOIN topics t
    ON t.classroom_id = a.classroom_id
   AND t.topic_name  = a.topic
   SET a.topic_id = t.topic_id
 WHERE a.topic_id IS NULL
   AND a.topic IS NOT NULL
   AND a.topic <> '';

-- Lookup indexes -----------------------------------------------------------
CALL gc_add_index('assignments', 'idx_assignments_classwork',
     'INDEX `idx_assignments_classwork` (`classroom_id`, `classwork_type`, `status`)');
CALL gc_add_index('assignments', 'idx_assignments_schedule',
     'INDEX `idx_assignments_schedule` (`status`, `scheduled_at`)');
CALL gc_add_index('assignments', 'idx_assignments_topic',
     'INDEX `idx_assignments_topic` (`topic_id`)');

DROP PROCEDURE IF EXISTS gc_add_column;
DROP PROCEDURE IF EXISTS gc_add_index;

-- ---------------------------------------------------------------------
-- Verification
-- ---------------------------------------------------------------------
-- SELECT classwork_type, status, COUNT(*) FROM assignments GROUP BY classwork_type, status;
-- SELECT COUNT(*) AS legacy_rows_without_topic_link
--   FROM assignments a LEFT JOIN topics t ON t.topic_id = a.topic_id
--  WHERE a.topic IS NOT NULL AND a.topic <> '' AND a.topic_id IS NULL;
-- SHOW INDEX FROM assignments WHERE Key_name IN
--   ('idx_assignments_classwork','idx_assignments_schedule','idx_assignments_topic');
--
-- Rollback
-- ---------------------------------------------------------------------
-- ALTER TABLE assignments DROP INDEX idx_assignments_topic;
-- ALTER TABLE assignments DROP INDEX idx_assignments_schedule;
-- ALTER TABLE assignments DROP INDEX idx_assignments_classwork;
-- ALTER TABLE assignments DROP COLUMN updated_at;
-- ALTER TABLE assignments DROP COLUMN show_class_summary;
-- ALTER TABLE assignments DROP COLUMN allow_peer_reply;
-- ALTER TABLE assignments DROP COLUMN allow_edit_answers;
-- ALTER TABLE assignments DROP COLUMN allow_late;
-- ALTER TABLE assignments DROP COLUMN published_at;
-- ALTER TABLE assignments DROP COLUMN scheduled_at;
-- ALTER TABLE assignments DROP COLUMN topic_id;
-- ALTER TABLE assignments DROP COLUMN status;
-- ALTER TABLE assignments DROP COLUMN classwork_type;
