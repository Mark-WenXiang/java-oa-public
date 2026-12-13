-- ----------------------------------------------------------------------------
-- 迁移：修复代码依赖但 schema 缺失/错误的列与主键自增
--   login.del          UserDaoImpl 新增/删除员工时写入，原表缺失导致 SQL 报错
--   attendance.id      代码 insert 不写主键，需 AUTO_INCREMENT
--   email.emailid      同上
--   schedule.scheduleid 同上
--   wages.wagesid      同上
--   processdetails.id  同上（报销、离职、审批申请共用）
--
-- 幂等：列/自增属性已存在时跳过，可重复执行。
-- 用法：mysql -u <用户> -p <库名> < 006_fix_login_and_auto_increment.sql
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS _fix_login_and_autoinc;
DELIMITER $$
CREATE PROCEDURE _fix_login_and_autoinc()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'login' AND COLUMN_NAME = 'del') THEN
        ALTER TABLE login
            ADD COLUMN del varchar(1) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT '0'
            COMMENT '软删除 0正常 1删除';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'attendance' AND COLUMN_NAME = 'id'
                     AND LOWER(EXTRA) LIKE '%auto_increment%') THEN
        ALTER TABLE attendance MODIFY COLUMN id int(11) NOT NULL AUTO_INCREMENT;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'email' AND COLUMN_NAME = 'emailid'
                     AND LOWER(EXTRA) LIKE '%auto_increment%') THEN
        ALTER TABLE email MODIFY COLUMN emailid int(40) NOT NULL AUTO_INCREMENT;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'schedule' AND COLUMN_NAME = 'scheduleid'
                     AND LOWER(EXTRA) LIKE '%auto_increment%') THEN
        ALTER TABLE schedule MODIFY COLUMN scheduleid int(11) NOT NULL AUTO_INCREMENT;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wages' AND COLUMN_NAME = 'wagesid'
                     AND LOWER(EXTRA) LIKE '%auto_increment%') THEN
        ALTER TABLE wages MODIFY COLUMN wagesid int(20) NOT NULL AUTO_INCREMENT COMMENT '工资编号\r\n';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'processdetails' AND COLUMN_NAME = 'id'
                     AND LOWER(EXTRA) LIKE '%auto_increment%') THEN
        ALTER TABLE processdetails MODIFY COLUMN id int(20) NOT NULL AUTO_INCREMENT;
    END IF;
END$$
DELIMITER ;
CALL _fix_login_and_autoinc();
DROP PROCEDURE _fix_login_and_autoinc;
