-- ----------------------------------------------------------------------------
-- 迁移：补齐代码依赖但 attendance.sql 中缺失的 3 张表
--   customer       客户表（Customer 模块全部 DAO 方法引用，整表不存在 → 静默失败）
--   img            用户头像表（UserDaoImpl 头像查询/新增/修改/删除 + 多处联表引用）
--   wagesdetails   工资发放明细表（WagesDaoImpl 发放记录查询/新增 + UserDaoImpl 软删）
--
-- 背景：对 src 下所有 Java SQL 做表名审计，与库中实际表比对后定位到这 3 张表
--       被代码引用但库中不存在。customer / img 的异常已在 Tomcat 日志中出现
--       （Table 'oa.customer' doesn't exist），wagesdetails 属潜伏故障。
--       这里的表结构按代码中 select/insert/update 反推得到，列名/类型与 pojo 对齐。
--
-- 幂等：全部使用 CREATE TABLE IF NOT EXISTS。若目标库已存在同名表（可能列定义更全），
--       脚本不会改动它，仅在缺失时创建。
-- 用法：
--       mysql -u <用户> -p <库名> < 003_create_missing_tables.sql
-- ----------------------------------------------------------------------------

-- 客户表
CREATE TABLE IF NOT EXISTS `customer` (
  `customerid` int(11) NOT NULL COMMENT '客户编号',
  `customercompany` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '客户公司',
  `customername` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `customerphone` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '客户电话',
  `customeremail` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '客户邮箱',
  `customercity` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '所在城市',
  `customerintroduct` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '客户介绍',
  `customerface` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '客户头像',
  `customerdel` varchar(1) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT '0' COMMENT '软删除 0正常 1删除',
  `customernote` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '客户备注',
  PRIMARY KEY (`customerid`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '客户表（代码依赖，原 schema 缺失）';

-- 用户头像表（每用户一行，userid 为主键）
CREATE TABLE IF NOT EXISTS `img` (
  `userid` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '用户编号',
  `username` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户名',
  `pic` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '头像路径',
  `del` varchar(1) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT '0' COMMENT '软删除 0正常 1删除',
  PRIMARY KEY (`userid`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '用户头像表（代码依赖，原 schema 缺失）';

-- 工资发放明细表（payid 自增，发薪时插入 null 由数据库生成）
CREATE TABLE IF NOT EXISTS `wagesdetails` (
  `payid` int(11) NOT NULL AUTO_INCREMENT COMMENT '发放记录编号',
  `userid` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户编号',
  `paywages` int(11) NULL DEFAULT NULL COMMENT '实发工资',
  `paytime` date NULL DEFAULT NULL COMMENT '发放日期',
  `del` varchar(1) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT '0' COMMENT '软删除 0正常 1删除',
  PRIMARY KEY (`payid`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '工资发放明细表（代码依赖，原 schema 缺失）';
