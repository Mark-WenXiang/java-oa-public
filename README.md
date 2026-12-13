<div align="center">

<img src="docs/banner.svg" alt="Java175 OA Banner" width="100%"/>

# Java175 OA 办公自动化系统

**轻量 OA 办公自动化系统 · 原生 Servlet + JSP + 手写 JDBC · 无框架 / 无 Maven**

一个 2022 年的老项目，经系统性修复与工程化整理后开源：跑通登录、安全加固、数据库 schema 补齐、日志规范化。

<p>
  <img alt="Java" src="https://img.shields.io/badge/Java-8-ED8B00?logo=openjdk&logoColor=white"/>
  <img alt="Servlet/JSP" src="https://img.shields.io/badge/Servlet%20%2F%20JSP-原生-007396"/>
  <img alt="MySQL" src="https://img.shields.io/badge/MySQL-5.5%20%2F%205.7%20%2F%208.0-4479A1?logo=mysql&logoColor=white"/>
  <img alt="Redis" src="https://img.shields.io/badge/Redis-缓存%20%2F%20限流-DC382D?logo=redis&logoColor=white"/>
  <img alt="Log" src="https://img.shields.io/badge/日志-SLF4J%20%2B%20Logback-informational"/>
</p>
<p>
  <img alt="framework" src="https://img.shields.io/badge/框架-无（原生）-lightgrey"/>
  <img alt="PRs" src="https://img.shields.io/badge/PRs-welcome-brightgreen"/>
  <img alt="maintained" src="https://img.shields.io/badge/维护中-yes-success"/>
</p>

<p>
  <a href="#-特性亮点">✨ 特性</a> ·
  <a href="#-功能模块">🧩 模块</a> ·
  <a href="#-界面截图">📸 截图</a> ·
  <a href="#-技术栈">🏗️ 技术栈</a> ·
  <a href="#-快速开始">🚀 快速开始</a> ·
  <a href="#-部署步骤">📦 部署文档</a>
</p>

</div>

---

## ✨ 特性亮点

| 方向 | 说明 |
|---|---|
| 🔐 **安全加固** | BCrypt 密码加密 · Redis 登录失败限流 · 搜索 SQL 注入参数化 · 忘记密码重置越权防护 · 敏感配置不入库 |
| 🗄️ **稳定可靠** | 修复数据库 schema 缺失导致的“静默失败” · SQL 异常显式抛出并记录完整堆栈 · MySQL 5.5 / 5.7 / 8.0 全兼容 |
| 🧩 **模块齐全** | 登录 / 部门 / 员工 / 邮件 / 客户 / 考勤 / 日程 / 工资 / 建议 / 审批 / 报销 / 离职 / 项目 |
| 🛠️ **工程化** | SLF4J + Logback 日志 · 清理模板残留 · 幂等数据库迁移脚本 · 完整部署文档 |

## 🧩 功能模块

登录 / 注册 / 忘记密码（短信验证码）、部门管理、员工管理、内部邮件、客户管理、考勤、日程、工资、建议（propose）、流程审批（process / processdetails）、报销（reimbursement）、离职申请（resignation）、项目管理（列表/搜索/创建/成员/进度/状态）。

## 📸 界面截图

以下均为修复后项目的真实运行截图，非设计稿。

> 截图环境：JDK 8 · Tomcat 9 · MySQL 8.0 · Redis 7；业务数据为本地演示数据。

| 登录页 | 系统主页 |
| :---: | :---: |
| <img src="docs/screenshots/01-login.jpg" alt="OA 系统登录页" width="100%"/> | <img src="docs/screenshots/02-dashboard.jpg" alt="OA 系统主页" width="100%"/> |

| 部门管理 | 客户管理 |
| :---: | :---: |
| <img src="docs/screenshots/03-departments.jpg" alt="部门管理页面" width="100%"/> | <img src="docs/screenshots/05-customers.jpg" alt="客户管理页面" width="100%"/> |

| 内部邮件 | 考勤日历 |
| :---: | :---: |
| <img src="docs/screenshots/04-emails.jpg" alt="内部邮件收件箱" width="100%"/> | <img src="docs/screenshots/06-attendance.jpg" alt="考勤日历页面" width="100%"/> |

## 🏗️ 技术栈

| 层 | 技术 |
|---|---|
| 语言 / 运行时 | Java 8 |
| Web | Servlet（`@WebServlet`/`@WebFilter` 注解，无 web.xml 配置）、JSP |
| 数据库 | MySQL（5.5 / 5.7 / 8.0 均已兼容），DBCP 连接池 |
| 缓存 | Redis（登录失败限流、忘记密码短信验证码），Jedis |
| 构建 | 手动 `javac` 编译，Lombok 注解处理 |
| 日志 | SLF4J + Logback |
| 其它 | fastjson、commons-fileupload、commons-beanutils、阿里云 OSS/短信（util） |

## 🚀 快速开始

> Windows 下可直接使用一键启停脚本，见 [README-本地运行.md](README-本地运行.md)。

```bash
# 1. 建库并导入完整 schema（单文件即可）
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS oa CHARACTER SET utf8 COLLATE utf8_general_ci;"
mysql -u root -p oa < sql/attendance.sql

# 2. 配置数据库与 Redis（填入真实账号密码，均不入库）
cp jdbc.properties.example web/WEB-INF/classes/jdbc.properties
cp src/redis.properties.example web/WEB-INF/classes/redis.properties

# 3. 编译并部署到 Tomcat（context=/oa），访问 http://localhost:8080/oa/index.jsp
#    默认账号 admin / 123456
```

详见下方[部署步骤](#-部署步骤)。

## 📦 部署步骤

环境要求：**JDK 8 · Tomcat 9 · MySQL 5.5+ · Redis 5+（需设密码）**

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
   填入真实账号密码。连接串已带 `useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai` 等参数（兼容 MySQL 5.5 老库）。`jdbc.properties` 已 gitignore，不会入库。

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

## 🔧 编译

无 Maven/Gradle，手动全量编译（必须整棵 `src`，否则单文件会因 classes 不在 classpath 报 `cannot find symbol`）：

```bash
CP="web/WEB-INF/lib/*:$CATALINA_HOME/lib/servlet-api.jar:$CATALINA_HOME/lib/jsp-api.jar:$CATALINA_HOME/lib/el-api.jar"
javac -encoding UTF-8 -cp "$CP" -processorpath "web/WEB-INF/lib/lombok.jar" \
      -d web/WEB-INF/classes $(find src -name '*.java')
# 资源文件 javac 不会自动复制，需手动拷贝：
cp src/logback.xml web/WEB-INF/classes/
```

修改 Java 类后需重启 Tomcat 生效。

## 📂 目录结构

```
java-oa/
├── src/                          # Java 源码
│   ├── com/wanho/java175/        # 按模块分包：login/user/department/email/customer/wages/...
│   │   └── util/                 # JDBCUtil / JDBCTemplate / MapperUtil / RedisUtil / AliyunConfig / ...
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

## 🔑 默认账号

- 账号：`admin`
- 密码：`123456`（数据库中以 BCrypt 哈希存储，部署后请尽快修改）

## 🧱 工程化底座

- **事务模板**：`JDBCTemplate.executeInTransaction` 通过线程绑定连接实现跨 DAO 事务，员工新增、级联删除已接入
- **通用分页**：`PageResult<T>` + `JDBCTemplate.queryPage`，统一总数、总页数、上一页/下一页判断
- **统一异常**：`AppException` + `ExceptionHandlingFilter`，页面请求转发主题化 `error.jsp`，AJAX 请求返回 JSON
- **参数校验**：`ValidationUtils` 统一必填、长度、手机号校验
- **访问日志与审计**：请求日志写入 `oa.log`，并异步落库 `audit_log`；管理员页面 `/auditLog.do?method=list`
- **服务端分页**：员工、部门、客户列表与审计日志统一使用 `PageResult` + `JDBCTemplate.queryPage`
- **REST API**：`/api/users`、`/api/departments`、`/api/audit-logs`，详见 [docs/API.md](docs/API.md)
- **缓存封装**：`CacheUtil` 提供命名空间 key、JSON 序列化和 cache-aside；部门列表已接入 60 秒缓存
- **依赖精简**：运行时 `web/WEB-INF/lib` 移除未引用的 Spring 与测试依赖，测试 jar 独立放在 `test/lib`
- **一键编译/测试**：`build.bat` / `test.bat`（PowerShell 脚本在 `deploy/`），JUnit 覆盖密码、校验、分页、缓存 14 个用例

```bash
# 运行包（内置 JRE 无 javac 时需指定 JDK）
build.bat -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-8.0.x-hotspot"
test.bat  -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-8.0.x-hotspot"

# 源码仓库方式需额外设置 Tomcat 根目录
set CATALINA_HOME=C:\apache-tomcat-9.0.x
```

## ⬆️ 已有旧库的升级（可选）

仅当你已有一个用旧版 `attendance.sql` 建的老库时才需要。`sql/migration/` 下的补丁均为**加性、幂等**（`IF NOT EXISTS` / `information_schema` 守卫），可重复执行、不改动已有数据：

```bash
cat sql/migration/*.sql | mysql -u root -p oa
```

补齐内容：`department` 4 列、`email.createday`、`customer`/`img`/`wagesdetails` 三张表、`wages.del`、`attendance.statesa`、`propose.createtime`、`schedule.time`、`login.del`、5 个主键自增属性与高频查询二级索引。Windows 一键脚本会在启动时自动执行这些迁移。

## 📜 日志

异常统一走 SLF4J + Logback（`src/logback.xml`），输出到控制台与 `${catalina.base}/logs/oa.log`（按天滚动，保留 15 天）。所有 `printStackTrace` 已替换为 `log.error(msg, e)`，保留完整堆栈。

## 🔐 敏感配置说明

数据库、Redis、阿里云 AccessKey 等敏感信息一律通过本地配置文件注入（`jdbc.properties` / `redis.properties` / `aliyun.properties`），均已加入 `.gitignore`，**不进入仓库与 git 历史**。各 `.example` 文件为配置模板。若需使用短信 / OSS 功能，请复制 `src/aliyun.properties.example` 为 `aliyun.properties` 并填入自己的密钥。

## 🛠️ 本次修复与工程化记录

- **跑通与基础**：补全配置、初始化数据库、跑通登录。
- **安全**：密码 BCrypt 加密；Redis 登录失败限流；Redis 密码认证；fastjson→1.2.83、commons-fileupload→1.5；4 处搜索 SQL 注入改参数化；忘记密码重置越权防护。
- **数据库 schema 补齐**：修复代码引用但库中缺失的表/列（详见 `sql/migration/`），这是各模块“页面 200 却无数据”的根因。
- **根因修复**：`MapperUtil` 对 `java.sql.Date/Time/Timestamp` 的映射；`schedule` 查询的 MySQL 8.0 兼容性。
- **工程化**：清理 62 个模板残留 HTML；引入 Logback 替代 `printStackTrace`；重写 README。
- **遗留补齐**：`AuthFilter` 静态资源放行补 `return`；`customer` 补新增入口；`JDBCTemplate` SQL 异常由吞掉改为抛出，根除静默失败。
- **安全清理**：移除硬编码阿里云 AccessKey，改为本地配置读取。

## 📌 已知遗留 / 后续计划

- 阶段 5：技术栈现代化（引入 Spring 等），暂缓。

## 🤝 贡献

欢迎 Issue 与 Pull Request。这是一个用于学习交流的老项目修复案例，欢迎一起完善。

---

<div align="center">
  <sub>原生 Servlet / JSP 的 2022 老项目 · 系统性修复与工程化后开源 · 如果对你有帮助，欢迎 ⭐ Star</sub>
</div>
