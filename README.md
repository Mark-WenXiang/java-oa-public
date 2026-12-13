# Java175 OA 办公自动化系统

一个基于 **原生 Servlet + JSP + 手写 JDBC** 的 OA（办公自动化）系统，2022 年的老项目，无 Maven/Gradle、无框架，按业务模块分包。本仓库在原始代码基础上完成了跑通修复、安全加固、数据库 schema 补齐与工程化整理。

## 技术栈

| 层 | 技术 |
|---|---|
| 语言 / 运行时 | Java 8 |
| Web | Servlet（`@WebServlet`/`@WebFilter` 注解，无 web.xml 配置）、JSP |
| 数据库 | MySQL（5.5 / 5.7 / 8.0 均已兼容），DBCP 连接池 |
| 缓存 | Redis（登录失败限流、忘记密码短信验证码），Jedis |
| 构建 | 手动 `javac` 编译，Lombok 注解处理 |
| 日志 | SLF4J + Logback |
| 其它 | fastjson、commons-fileupload、commons-beanutils、阿里云 OSS/短信（util） |

## 功能模块

登录 / 注册 / 忘记密码（短信验证码）、部门管理、员工管理、内部邮件、客户管理、考勤、日程、工资、建议（propose）、流程审批（process / processdetails）、报销（reimbursement）、离职申请（resignation）、项目（project）。

## 目录结构

```
java-oa/
├── src/                          # Java 源码
│   ├── com/wanho/java175/        # 按模块分包：login/user/department/email/customer/wages/...
│   │   └── util/                 # JDBCUtil / JDBCTemplate / MapperUtil / RedisUtil / ...
│   ├── logback.xml               # 日志配置（构建时复制到 classes）
│   └── redis.properties.example  # Redis 配置模板
├── sql/
│   ├── attendance.sql            # 完整建库脚本（单文件即可建出全部表与列）
│   └── migration/                # 旧库升级补丁 001~005（幂等，可重复执行）
├── web/                          # Web 应用根目录（部署到 Tomcat，context=/oa）
│   ├── WEB-INF/
│   │   ├── classes/              # 编译输出 + jdbc/redis/logback 配置（已 gitignore）
│   │   └── lib/                  # 全部依赖 jar
│   ├── *.jsp                     # 页面
│   └── js/ css/ img/             # 静态资源
├── jdbc.properties.example       # 数据库配置模板
└── README.md
```

## 环境要求

- JDK 8
- Tomcat 9
- MySQL 5.5+（含 8.0）
- Redis 5+（需设置密码）

## 部署步骤

1. **建库并导入 schema**（单文件即完整，含全部表与列）：
   ```bash
   mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS oa CHARACTER SET utf8 COLLATE utf8_general_ci;"
   mysql -u root -p oa < sql/attendance.sql
   ```
   > `attendance.sql` 含 `DROP TABLE IF EXISTS`，重复导入会清空重建。

2. **配置数据库连接**：
   ```bash
   cp jdbc.properties.example web/WEB-INF/classes/jdbc.properties
   ```
   编辑该文件填入真实账号密码。连接串已带 `useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai` 等参数（兼容 MySQL 5.5 老库）。`jdbc.properties` 已 gitignore，不会入库。

3. **配置 Redis**：
   ```bash
   cp src/redis.properties.example web/WEB-INF/classes/redis.properties
   ```
   填入 `redis.host` / `redis.port` / `redis.pass`。已 gitignore。

4. **编译源码**（见下节）。

5. **部署到 Tomcat**：将 `web/` 作为应用根，context path 设为 `/oa`。可用 `conf/Catalina/localhost/oa.xml`：
   ```xml
   <Context docBase="/path/to/java-oa/web" path="/oa" reloadable="true" />
   ```

6. **启动 Redis 与 Tomcat**，访问 `http://localhost:8080/oa/index.jsp`。

## 编译

无 Maven/Gradle，手动全量编译（必须整棵 `src`，否则单文件会因 classes 不在 classpath 报 `cannot find symbol`）：

```bash
CP="web/WEB-INF/lib/*:$CATALINA_HOME/lib/servlet-api.jar:$CATALINA_HOME/lib/jsp-api.jar:$CATALINA_HOME/lib/el-api.jar"
javac -encoding UTF-8 -cp "$CP" -processorpath "web/WEB-INF/lib/lombok.jar" \
      -d web/WEB-INF/classes $(find src -name '*.java')
# 资源文件 javac 不会自动复制，需手动拷贝：
cp src/logback.xml web/WEB-INF/classes/
```

修改 Java 类后需重启 Tomcat 生效。

## 默认账号

- 账号：`admin`
- 密码：`123456`（数据库中以 BCrypt 哈希存储）

## 已有旧库的升级（可选）

仅当你已有一个用旧版 `attendance.sql` 建的老库时才需要。`sql/migration/` 下的补丁均为**加性、幂等**（`IF NOT EXISTS` / `information_schema` 守卫），可重复执行、不改动已有数据：

```bash
cat sql/migration/001_*.sql sql/migration/002_*.sql sql/migration/003_*.sql \
    sql/migration/004_*.sql sql/migration/005_*.sql | mysql -u root -p oa
```

补齐内容：`department` 4 列、`email.createday`、`customer`/`img`/`wagesdetails` 三张表、`wages.del`、`attendance.statesa`、`propose.createtime`、`schedule.time`。

## 日志

异常统一走 SLF4J + Logback（`src/logback.xml`），输出到控制台与 `${catalina.base}/logs/oa.log`（按天滚动，保留 15 天）。所有 `printStackTrace` 已替换为 `log.error(msg, e)`，保留完整堆栈。

## 本次修复与工程化记录

- **跑通与基础**：补全配置、初始化数据库、跑通登录。
- **安全**：密码 BCrypt 加密；Redis 登录失败限流；Redis 密码认证；fastjson→1.2.83、commons-fileupload→1.5；4 处搜索 SQL 注入改参数化；忘记密码重置越权防护。
- **数据库 schema 补齐**：修复代码引用但库中缺失的表/列（详见 `sql/migration/`），这是各模块“页面 200 却无数据”的根因。
- **根因修复**：`MapperUtil` 对 `java.sql.Date/Time/Timestamp` 的映射；`schedule` 查询的 MySQL 8.0 兼容性。
- **工程化**：清理 62 个模板残留 HTML；引入 Logback 替代 `printStackTrace`；重写本 README。
- **遗留补齐**：`AuthFilter` 静态资源放行补 `return`；`customer` 补新增入口；`JDBCTemplate` SQL 异常由吞掉改为抛出（显式失败 + 完整 SQL/堆栈日志），根除静默失败。

## 已知遗留 / 后续计划

- 阶段 5：技术栈现代化（引入 Spring 等），暂缓。
