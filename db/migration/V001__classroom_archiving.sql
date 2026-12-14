-- =====================================================================
-- Google Classroom clone - ordered, non-destructive migration
-- File: db/migration/V001__classroom_archiving.sql
-- Target: MySQL 8.0 (live DB verified on 8.0.46)
-- Scope: adds classroom archive flags only.
--
-- SAFETY
--   * Additive only: no DROP / TRUNCATE / DELETE of user data.
--   * Re-runnable: every change is guarded against information_schema.
--   * Run with the `mysql` client or MySQL Workbench in script mode
--     (the DELIMITER directive is a client feature).
--
-- APPLY ORDER
--   Run V001 .. V009 in numeric order, once, before starting the app
--   with hibernate.hbm2ddl.auto=update. See DATABASE_MIGRATION.md.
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
DELIMITER ;

CALL gc_add_column('classrooms', 'archived',    'BIT(1) NULL DEFAULT b''0''');
CALL gc_add_column('classrooms', 'archived_at', 'DATETIME NULL');

UPDATE classrooms SET archived = b'0' WHERE archived IS NULL;

DROP PROCEDURE IF EXISTS gc_add_column;

-- ---------------------------------------------------------------------
-- Verification
-- ---------------------------------------------------------------------
-- SELECT COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT
--   FROM information_schema.COLUMNS
--  WHERE TABLE_SCHEMA = DATABASE()
--    AND TABLE_NAME = 'classrooms'
--    AND COLUMN_NAME IN ('archived', 'archived_at');
--
-- Rollback (only if this migration must be undone)
-- ---------------------------------------------------------------------
-- ALTER TABLE classrooms DROP COLUMN archived_at;
-- ALTER TABLE classrooms DROP COLUMN archived;
