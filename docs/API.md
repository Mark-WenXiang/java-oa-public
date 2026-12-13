# OA 只读 REST API

认证沿用现有会话：先登录拿到 `JSESSIONID`，后续请求携带 Cookie。未登录访问 `/api/*` 返回 JSON 401。

```bash
curl -c cookie.txt -X POST "http://localhost:8081/oa/login.do?method=login" \
  -d "userid=admin&psd=123456"

curl -b cookie.txt "http://localhost:8081/oa/api/users?pageNo=1&pageSize=10&sch="
```

统一响应结构：

```json
{ "status": 200, "msg": "OK", "data": { } }
```

## 接口

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/oa/api/users?pageNo=1&pageSize=10&sch=` | 员工分页列表，支持编号/姓名/部门/职位/性别搜索 |
| GET | `/oa/api/departments` | 部门列表 |
| GET | `/oa/api/audit-logs?pageNo=1&pageSize=20` | 审计日志分页，仅管理员 |

## 分页数据

```json
{
  "pageNo": 1,
  "pageSize": 10,
  "total": 13,
  "totalPages": 2,
  "offset": 0,
  "hasPrev": false,
  "hasNext": true,
  "list": []
}
```

## 错误

| HTTP | 场景 |
|---|---|
| 401 | 未登录 |
| 403 | 非管理员访问审计日志 |
| 404 | 接口不存在 |
| 405 | 使用了 GET 以外的方法 |
| 500 | 服务端异常 |
