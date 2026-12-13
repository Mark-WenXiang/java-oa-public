-- ----------------------------------------------------------------------------
-- 迁移：为高频查询补充二级索引（原库除主键外无索引）
-- 大字段使用前缀索引，兼容 InnoDB Compact 行格式的 767 字节限制。
-- 幂等：按索引名判断，已存在时跳过。
-- 用法：mysql -u <用户> -p <库名> < 007_add_indexes.sql
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS _add_query_indexes;
DELIMITER $$
CREATE PROCEDURE _add_query_indexes()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'email' AND INDEX_NAME = 'idx_email_getemail_states') THEN
        CREATE INDEX idx_email_getemail_states ON email (getemail(191), states);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'user' AND INDEX_NAME = 'idx_user_phone') THEN
        CREATE INDEX idx_user_phone ON user (phone);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'user' AND INDEX_NAME = 'idx_user_email') THEN
        CREATE INDEX idx_user_email ON user (email);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'attendance' AND INDEX_NAME = 'idx_attendance_user_ymd') THEN
        CREATE INDEX idx_attendance_user_ymd ON attendance (userid, ymd);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'schedule' AND INDEX_NAME = 'idx_schedule_userid') THEN
        CREATE INDEX idx_schedule_userid ON schedule (userid(191));
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wages' AND INDEX_NAME = 'idx_wages_userid') THEN
        CREATE INDEX idx_wages_userid ON wages (userid);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'propose' AND INDEX_NAME = 'idx_propose_setuserid') THEN
        CREATE INDEX idx_propose_setuserid ON propose (setuserid);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'processdetails' AND INDEX_NAME = 'idx_processdetails_states') THEN
        CREATE INDEX idx_processdetails_states ON processdetails (states(191));
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wagesdetails' AND INDEX_NAME = 'idx_wagesdetails_userid') THEN
        CREATE INDEX idx_wagesdetails_userid ON wagesdetails (userid);
    END IF;
END$$
DELIMITER ;
CALL _add_query_indexes();
DROP PROCEDURE _add_query_indexes;
