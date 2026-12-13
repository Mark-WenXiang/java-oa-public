-- ----------------------------------------------------------------------------
-- 迁移：修复项目模块 schema 并补齐项目关联索引
--   project 状态列原名为 "state\n\ns"（建表脚本换行错误）→ 统一为 state
--   project.rate 由 varchar(1) 扩为 varchar(3)，支持 0-100 进度
--   user_project.user_project_id 改为 AUTO_INCREMENT
--   补充项目名称/状态/软删除和成员关联索引
-- 幂等：列/自增/索引存在时跳过。
-- 用法：mysql -u <用户> -p <库名> < 009_fix_project_schema.sql
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS _fix_project_schema;
DELIMITER $$
CREATE PROCEDURE _fix_project_schema()
BEGIN
    DECLARE bad_state_column VARCHAR(64) DEFAULT NULL;

    SELECT COLUMN_NAME INTO bad_state_column
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'project'
      AND COLUMN_NAME LIKE 'state%s'
      AND COLUMN_NAME <> 'state'
    LIMIT 1;

    IF bad_state_column IS NOT NULL THEN
        SET @ddl = CONCAT('ALTER TABLE project CHANGE COLUMN `',
                          REPLACE(bad_state_column, '`', '``'),
                          '` state varchar(1) NULL DEFAULT NULL');
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'project' AND COLUMN_NAME = 'state') THEN
        ALTER TABLE project ADD COLUMN state varchar(1) NULL DEFAULT NULL;
    END IF;
END$$
DELIMITER ;
CALL _fix_project_schema();
DROP PROCEDURE _fix_project_schema;

ALTER TABLE project MODIFY COLUMN rate varchar(3) NULL DEFAULT NULL;
ALTER TABLE user_project MODIFY COLUMN user_project_id int NOT NULL AUTO_INCREMENT;

DROP PROCEDURE IF EXISTS _add_project_indexes;
DELIMITER $$
CREATE PROCEDURE _add_project_indexes()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'project' AND INDEX_NAME = 'idx_project_pname') THEN
        ALTER TABLE project ADD INDEX idx_project_pname (pname);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'project' AND INDEX_NAME = 'idx_project_state') THEN
        ALTER TABLE project ADD INDEX idx_project_state (state);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'project' AND INDEX_NAME = 'idx_project_del') THEN
        ALTER TABLE project ADD INDEX idx_project_del (del);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'user_project'
                     AND INDEX_NAME = 'uk_user_project_user_pid') THEN
        IF NOT EXISTS (SELECT 1 FROM (
            SELECT userid, pid FROM user_project GROUP BY userid, pid HAVING COUNT(*) > 1
        ) duplicated_members) THEN
            ALTER TABLE user_project ADD UNIQUE KEY uk_user_project_user_pid (userid, pid);
        END IF;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'user_project' AND INDEX_NAME = 'idx_user_project_pid') THEN
        ALTER TABLE user_project ADD INDEX idx_user_project_pid (pid);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'attendance' AND INDEX_NAME = 'uk_attendance_user_ymd') THEN
        IF NOT EXISTS (SELECT 1 FROM (
            SELECT userid, ymd FROM attendance GROUP BY userid, ymd HAVING COUNT(*) > 1
        ) duplicated_attendance) THEN
            ALTER TABLE attendance ADD UNIQUE KEY uk_attendance_user_ymd (userid, ymd);
        END IF;
    END IF;
END$$
DELIMITER ;
CALL _add_project_indexes();
DROP PROCEDURE _add_project_indexes;
