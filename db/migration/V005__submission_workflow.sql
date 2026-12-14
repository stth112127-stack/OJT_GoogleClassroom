-- =====================================================================
-- Google Classroom clone - ordered, non-destructive migration
-- File: db/migration/V005__submission_workflow.sql
-- Target: MySQL 8.0
-- Scope: text/file/link turn-in, status lifecycle and returned work on
--        the existing `assignment_submissions` table.
--
-- SAFETY
--   * Additive columns only; existing file/grade/feedback data is kept.
--   * Existing rows are marked TURNED_IN so their state is unchanged.
--   * The duplicate-preventing unique index is only created when a
--     duplicate check finds zero conflicting rows.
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

DROP PROCEDURE IF EXISTS gc_add_unique_index_safe$$
CREATE PROCEDURE gc_add_unique_index_safe(IN p_table VARCHAR(64), IN p_index VARCHAR(64), IN p_columns VARCHAR(255))
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = p_table
          AND INDEX_NAME = p_index
    ) THEN
        SET @gc_dupes = 0;
        SET @gc_check = CONCAT(
            'SELECT COUNT(*) INTO @gc_dupes FROM (SELECT ',
            p_columns, ' FROM `', p_table,
            ' GROUP BY ', p_columns, ' HAVING COUNT(*) > 1) gc_dup');
        PREPARE gc_stmt FROM @gc_check;
        EXECUTE gc_stmt;
        DEALLOCATE PREPARE gc_stmt;
        IF @gc_dupes = 0 THEN
            SET @gc_ddl = CONCAT('ALTER TABLE `', p_table,
                '` ADD UNIQUE INDEX `', p_index, '` (', p_columns, ')');
            PREPARE gc_stmt FROM @gc_ddl;
            EXECUTE gc_stmt;
            DEALLOCATE PREPARE gc_stmt;
        END IF;
    END IF;
END$$
DELIMITER ;

CALL gc_add_column('assignment_submissions', 'stored_name',  'VARCHAR(255) NULL');
CALL gc_add_column('assignment_submissions', 'content_type', 'VARCHAR(150) NULL');
CALL gc_add_column('assignment_submissions', 'text_answer',  'TEXT NULL');
CALL gc_add_column('assignment_submissions', 'link_url',     'VARCHAR(500) NULL');
CALL gc_add_column('assignment_submissions', 'status',       'VARCHAR(20) NOT NULL DEFAULT ''TURNED_IN''');
CALL gc_add_column('assignment_submissions', 'updated_at',   'DATETIME NULL');
CALL gc_add_column('assignment_submissions', 'returned_at',  'DATETIME NULL');

UPDATE assignment_submissions SET status = 'TURNED_IN'
 WHERE status IS NULL OR status = '';

-- One submission per student per assignment (guard means no data is lost).
CALL gc_add_unique_index_safe('assignment_submissions', 'uk_submission_student',
     'assignment_id, student_id');

DROP PROCEDURE IF EXISTS gc_add_column;
DROP PROCEDURE IF EXISTS gc_add_unique_index_safe;

-- ---------------------------------------------------------------------
-- Verification
-- ---------------------------------------------------------------------
-- SELECT status, COUNT(*) FROM assignment_submissions GROUP BY status;
-- SHOW INDEX FROM assignment_submissions WHERE Key_name = 'uk_submission_student';
-- If the unique index was skipped, inspect duplicates with:
-- SELECT assignment_id, student_id, COUNT(*) FROM assignment_submissions
--  GROUP BY assignment_id, student_id HAVING COUNT(*) > 1;
--
-- Rollback
-- ---------------------------------------------------------------------
-- ALTER TABLE assignment_submissions DROP INDEX uk_submission_student;
-- ALTER TABLE assignment_submissions DROP COLUMN returned_at;
-- ALTER TABLE assignment_submissions DROP COLUMN updated_at;
-- ALTER TABLE assignment_submissions DROP COLUMN status;
-- ALTER TABLE assignment_submissions DROP COLUMN link_url;
-- ALTER TABLE assignment_submissions DROP COLUMN text_answer;
-- ALTER TABLE assignment_submissions DROP COLUMN content_type;
-- ALTER TABLE assignment_submissions DROP COLUMN stored_name;
