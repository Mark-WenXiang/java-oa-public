-- ----------------------------------------------------------------------------
-- 迁移：为 wages 表补齐代码依赖的 del 列
--   del  软删除标记，'0'=正常 '1'=已删除
--
-- 背景：WagesDaoImpl 的 selectAll/selectMoney/selectNoPay 都带 and w.del=0，
--       UserDaoImpl.addWages 插入时写 del=0、delWages 把 del 置 1；但 attendance.sql
--       的 wages 表只有 wagesid/userid/money/overtimepay/bonus/yearmonth，没有 del，
--       导致工资模块查询抛 "Unknown column 'w.del'"（被 JDBCTemplate 吞掉后静默失败）。
--
-- 用法（在目标库上执行，脚本幂等，可重复运行）：
--       mysql -u <用户> -p <库名> < 004_wages_add_del.sql
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS _wages_add_del;
DELIMITER $$
CREATE PROCEDURE _wages_add_del()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wages' AND COLUMN_NAME = 'del') THEN
        ALTER TABLE wages ADD COLUMN del varchar(1) NOT NULL DEFAULT '0' COMMENT '软删除 0正常 1删除';
    END IF;
END$$
DELIMITER ;
CALL _wages_add_del();
DROP PROCEDURE _wages_add_del;

-- 存量行统一标记为未删除
UPDATE wages SET del = '0' WHERE del IS NULL;
