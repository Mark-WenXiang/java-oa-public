-- ----------------------------------------------------------------------------
-- 迁移：补齐 3 处代码依赖但表中缺失的列（全模块广扫时从 Tomcat 日志定位）
--   attendance.statesa  下午考勤状态（Attendance.statesa；select/update 均引用）
--   propose.createtime  建议创建时间（Propose.createtime，java.sql.Date；
--                        selectAll/selectNoStates/insert/order by 均引用）
--   schedule.time       日程时间点（Schedule.time，java.sql.Time；select/insert 引用，
--                        原表只有一个同类型的 date 列、没有 time，导致 SQL 语法报错）
--
-- 说明：均为加性迁移（ADD COLUMN IF NOT EXISTS），不改动任何已有列或数据；
--       若目标库已存在对应列（用户真实库 schema 可能本就齐全），脚本跳过。
-- 用法：
--       mysql -u <用户> -p <库名> < 005_add_missing_columns.sql
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS _add_missing_cols;
DELIMITER $$
CREATE PROCEDURE _add_missing_cols()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'attendance' AND COLUMN_NAME = 'statesa') THEN
        ALTER TABLE attendance ADD COLUMN statesa varchar(1) NULL DEFAULT NULL COMMENT '下午考勤状态';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'propose' AND COLUMN_NAME = 'createtime') THEN
        ALTER TABLE propose ADD COLUMN createtime datetime NULL DEFAULT NULL COMMENT '创建时间';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'schedule' AND COLUMN_NAME = 'time') THEN
        ALTER TABLE schedule ADD COLUMN time time NULL DEFAULT NULL COMMENT '日程时间点';
    END IF;
END$$
DELIMITER ;
CALL _add_missing_cols();
DROP PROCEDURE _add_missing_cols;
