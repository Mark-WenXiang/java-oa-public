-- ----------------------------------------------------------------------------
-- 迁移：为 email 表补齐代码依赖的 createday 列
--   createday  创建日期（Email.createday，java.sql.Date；select/insert/order by 均引用）
--
-- 背景：EmailDaoImpl 的查询、搜索、发信都 select/insert/order by createday，
--       EmailController.sendEmail 也会给 Email.createday 赋当前日期；但 attendance.sql
--       的 email 表只有 createtime(updatetime) 两列时间，没有 createday。
--       JDBCTemplate 吞掉 "Unknown column 'createday'"，邮件模块静默失败。
--
-- 用法（在目标库上执行，脚本幂等，可重复运行）：
--       mysql -u <用户> -p <库名> < 002_email_add_createday.sql
-- 说明：不指定 USE，请在连接时选定库名；脚本通过 DATABASE() 定位当前库。
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS _email_add_createday;
DELIMITER $$
CREATE PROCEDURE _email_add_createday()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'email' AND COLUMN_NAME = 'createday') THEN
        ALTER TABLE email ADD COLUMN createday date NULL COMMENT '创建日期';
    END IF;
END$$
DELIMITER ;
CALL _email_add_createday();
DROP PROCEDURE _email_add_createday;

-- 存量行用 createtime 的日期部分回填 createday，保证 order by createday 对旧数据也正确
UPDATE email SET createday = DATE(createtime) WHERE createday IS NULL AND createtime IS NOT NULL;
