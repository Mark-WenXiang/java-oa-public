-- ----------------------------------------------------------------------------
-- 迁移：为 department 表补齐代码依赖的 4 个列
--   createtime            创建时间（Department.createtime / 各查询、insert）
--   updatetime            更新时间（Department.updatetime / update、insert）
--   del                   软删除标记，'0'=正常 '1'=已删除（selectAll/delete 等 where del=0）
--   informationdepartment 部门详情（selectInformation / information-department.jsp）
--
-- 背景：原 attendance.sql 中 department 仅建了 departmentid/name/introduce 三列，
--       而 DepartmentDaoImpl 全部方法都引用上述 4 列，JDBCTemplate 又吞掉 SQLException，
--       导致部门模块（列表/搜索/详情/新增/修改/删除）静默失败、页面有 200 却无数据。
--
-- 用法（在目标库上执行，脚本幂等，可重复运行）：
--       mysql -u <用户> -p <库名> < 001_department_add_columns.sql
-- 说明：不指定 USE，请在连接时选定库名；脚本通过 DATABASE() 定位当前库。
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS _department_add_cols;
DELIMITER $$
CREATE PROCEDURE _department_add_cols()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'department' AND COLUMN_NAME = 'createtime') THEN
        ALTER TABLE department ADD COLUMN createtime datetime NULL COMMENT '创建时间';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'department' AND COLUMN_NAME = 'updatetime') THEN
        ALTER TABLE department ADD COLUMN updatetime datetime NULL COMMENT '更新时间';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'department' AND COLUMN_NAME = 'del') THEN
        ALTER TABLE department ADD COLUMN del varchar(1) NOT NULL DEFAULT '0' COMMENT '软删除 0正常 1删除';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'department' AND COLUMN_NAME = 'informationdepartment') THEN
        ALTER TABLE department ADD COLUMN informationdepartment varchar(255) NULL COMMENT '部门详情';
    END IF;
END$$
DELIMITER ;
CALL _department_add_cols();
DROP PROCEDURE _department_add_cols;

-- 存量数据统一标记为未删除，避免 del 为 NULL 被 where del=0 过滤掉
UPDATE department SET del = '0' WHERE del IS NULL;
