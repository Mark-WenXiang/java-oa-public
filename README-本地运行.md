# OA 系统 · Windows 本地运行脚本

本目录提供 Windows 下的一键启动/停止脚本，适用于两种目录结构：

- **运行包**：项目根目录下有 `java-oa\web`、`jre\`、`apache-tomcat-*`、`mysql-oa\`
- **源码仓库**：项目根目录下直接是 `web\`、`src\`、`sql\`

脚本会自动识别上述结构。启动/停止包含端口冲突检测、进程残留清理、HTTP 健康检查和失败回滚。

## 运行拓扑

| 组件 | 默认地址 | 说明 |
|---|---|---|
| OA 应用 | `http://localhost:8081/oa/index.jsp` | Tomcat 9，上下文 `/oa` |
| OA MySQL | `127.0.0.1:3308` | 独立数据目录 `mysql-oa/data` |
| Redis | `127.0.0.1:6379` | 可选；未启动时登录限流降级，短信功能不可用 |

> 8080 默认留给其它项目，OA 固定使用 8081，避免端口冲突。

## 前置条件

- Windows PowerShell 5.1+
- JRE 8 / JDK 8
- Tomcat 9
- MySQL 8（脚本使用 `mysqld` / `mysql` / `mysqladmin` 命令行）
- Redis 可选

运行包会内置 JRE、Tomcat 和便携 MySQL；源码仓库方式需要自行准备，并先按主 README 的编译章节把 `src` 编译到 `web\WEB-INF\classes`，否则 JSP 可访问但登录等 Servlet 会返回 404。

也可以通过环境变量指定：

| 变量 | 用途 |
|---|---|
| `JAVA_HOME` | JRE/JDK 根目录 |
| `CATALINA_HOME` | Tomcat 根目录 |
| `OA_MYSQL_HOME` | 包含 `bin\mysqld.exe` 的 MySQL 根目录 |

也可以创建 `deploy\oa-config.local.ps1`（已 gitignore）覆盖默认配置：

```powershell
@{
  MySqlHome = 'D:\mysql\mysql-8.0'
  MySqlPort = 3308
  TomcatPort = 8081
  MySqlRootPassword = ''
}
```

## 一键启动

双击 **`一键部署.bat`**。管理器会：

1. 校验 JRE、Tomcat、MySQL、SQL 和配置文件
2. 清理上次失败遗留的 PID、JSP 缓存和临时文件
3. 启动或复用 OA MySQL
4. 自动创建数据库/账号；空库自动导入 `sql\attendance.sql` 并补齐 admin 种子数据
5. 自动执行 `sql\migration\*.sql` 幂等迁移（补列、主键自增、二级索引）
6. 启动或复用 Tomcat
7. 等待 `/oa/index.jsp` 返回 HTTP 200 后写入 `deploy\run\oa-state.json`

访问：

```
http://localhost:8081/oa/index.jsp
账号：admin
密码：123456
```

重复运行启动脚本是安全的：已健康运行的服务会被识别并复用。

## 一键停止

双击 **`一键关闭.bat`**。管理器会：

1. 优先优雅停止 Tomcat 和 MySQL
2. 超时则按 PID + 命令行路径精确强杀 OA 进程，不误杀其它 Java/MySQL 程序
3. 二次扫描并清理残留的 OA `java.exe` / `mysqld.exe`
4. 删除状态文件、旧 PID、MySQL pid、JSP 编译缓存和 Tomcat 临时文件
5. 校验 8081/3308 已释放且无 OA 进程残留

全部通过后输出 `OA stopped cleanly`。停止脚本可重复执行。

## 填充演示数据

双击 **`填充数据.bat`**（或运行 `oa-manager.ps1 -Action SeedDemo`）。脚本使用 `INSERT IGNORE` / 固定编号，**幂等且不覆盖已有记录**，会补齐：

- 5 个部门、5 个职位、12 名员工（所有演示账号密码均为 `123456`）
- 8 个项目及成员关系、项目任务
- 12 个有效客户 + 1 个回收站样例
- 25 条考勤、12 条日程、12 条工资、6 条发放记录
- 10 封内部邮件、6 条建议、4 类流程与 8 条审批样例

填充完成后 MySQL 会保持运行，直接双击 `一键部署.bat` 即可查看数据。源码仓库方式需先按上文配置 JRE/Tomcat/MySQL。

## 编译与测试

```powershell
# 运行包内置 JRE 不含 javac，需要指定 JDK 8
.\build.bat -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-8.0.x-hotspot"
.\test.bat  -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-8.0.x-hotspot"
```

源码仓库方式编译时还需要设置 `CATALINA_HOME` 指向 Tomcat 9。测试覆盖密码校验、参数校验、分页与缓存回源，共 14 个 JUnit 用例。REST API 说明见 [docs/API.md](docs/API.md)。

## 常用命令

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File deploy\oa-manager.ps1 -Action Status
powershell -NoProfile -ExecutionPolicy Bypass -File deploy\oa-manager.ps1 -Action Start
powershell -NoProfile -ExecutionPolicy Bypass -File deploy\oa-manager.ps1 -Action Stop
powershell -NoProfile -ExecutionPolicy Bypass -File deploy\oa-manager.ps1 -Action Restart
powershell -NoProfile -ExecutionPolicy Bypass -File deploy\oa-manager.ps1 -Action InitDb
```

## 配置

- `deploy\oa-config.ps1`：端口、路径、账号等默认值
- `deploy\oa-config.local.ps1`：本机覆盖配置，已 gitignore
- `web\WEB-INF\classes\jdbc.properties` / `redis.properties`：应用实际配置（不入库），可通过 `deploy\02-config.bat` 生成

## 日志与排障

- 管理器：`deploy\logs\oa-manager.log`
- MySQL：`deploy\logs\mysqld.stdout.log`、`mysqld.stderr.log`
- Tomcat：`deploy\logs\tomcat.stdout.log`、`tomcat.stderr.log`
- 应用日志：`apache-tomcat-9.0.125\logs\oa.log`

常见情况：

- **端口被非 OA 程序占用**：启动会直接报错并回滚本次拉起的服务，不会强杀占用程序。请关闭占用程序或修改 `oa-config.local.ps1`。
- **MySQL 启动失败**：检查 `OA_MYSQL_HOME` / `MySqlHome` 和 `mysql-oa\my.ini`，查看 `mysqld.stderr.log`。
- **数据库已有数据但缺核心表**：管理器会拒绝自动导入，避免 `attendance.sql` 的 `DROP TABLE` 误伤数据。请先备份并手动处理。
- **Redis 未启动**：登录正常（限流 fail-open），忘记密码/短信验证码不可用。
- **本地联调忘记密码**：Redis 必须可用；在 `web\WEB-INF\classes\aliyun.properties` 设置 `sms.debug=true` 后，验证码会返回前端（生产环境必须为 `false`）。

## 中文路径说明

MySQL 8 for Windows 无法使用包含非 ASCII 字符的数据路径。若项目所在路径含中文，脚本会自动把 MySQL 运行目录放到：

```
%PUBLIC%\java-oa-local\mysql-<路径哈希>
```

并在 `deploy\oa-config.local.ps1` 中可用 `MySqlDir` 手动覆盖。

## 说明

- `attendance.sql` 含 `DROP TABLE`，只会在空库时由管理器自动导入。
- `jdbc.properties`、`redis.properties`、`oa-config.local.ps1` 均不入库。
- 运行状态文件 `deploy\run\oa-state.json` 记录实际监听端口的 PID；停止成功后自动删除。
