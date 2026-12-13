package com.wanho.java175.api;

import com.alibaba.fastjson.JSON;
import com.wanho.java175.audit.pojo.AuditLog;
import com.wanho.java175.audit.service.AuditLogService;
import com.wanho.java175.department.service.DepartmentService;
import com.wanho.java175.department.service.impl.DepartmentServiceImpl;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.user.service.UserService;
import com.wanho.java175.user.service.impl.UserServiceImpl;
import com.wanho.java175.util.AppException;
import com.wanho.java175.util.PageResult;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 只读 REST API：
 *   GET /api/users?pageNo=1&pageSize=10&sch=
 *   GET /api/departments
 *   GET /api/audit-logs?pageNo=1&pageSize=20（仅管理员）
 * 认证沿用现有会话 Cookie。
 */
@WebServlet("/api/*")
@Slf4j
public class ApiServlet extends HttpServlet {
    private UserService userService = new UserServiceImpl();
    private DepartmentService departmentService = new DepartmentServiceImpl();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        prepare(response);
        String path = request.getPathInfo();
        try {
            if ("/users".equals(path)) {
                int pageNo = parseInt(request.getParameter("pageNo"), 1);
                int pageSize = Math.min(parseInt(request.getParameter("pageSize"), 10), 50);
                String sch = request.getParameter("sch");
                PageResult<User> page = userService.selectPage(sch == null ? "" : sch.trim(), pageNo, pageSize);
                write(response, 200, "OK", page);
                return;
            }
            if ("/departments".equals(path)) {
                write(response, 200, "OK", departmentService.selectAll());
                return;
            }
            if ("/audit-logs".equals(path)) {
                HttpSession session = request.getSession(false);
                String positionId = session == null ? null : (String) session.getAttribute("MyPositionID");
                if (!"1".equals(positionId)) {
                    write(response, 403, "无权访问审计日志", null);
                    return;
                }
                int pageNo = parseInt(request.getParameter("pageNo"), 1);
                int pageSize = Math.min(parseInt(request.getParameter("pageSize"), 20), 100);
                PageResult<AuditLog> page = AuditLogService.queryPage(pageNo, pageSize);
                write(response, 200, "OK", page);
                return;
            }
            write(response, 404, "接口不存在", null);
        } catch (AppException e) {
            write(response, e.getStatusCode(), e.getMessage(), null);
        } catch (Exception e) {
            log.error("API 请求处理异常: {} {}", request.getMethod(), request.getRequestURI(), e);
            write(response, 500, "服务异常", null);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        prepare(response);
        write(response, 405, "当前 API 仅支持 GET", null);
    }

    private void prepare(HttpServletResponse response) {
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
    }

    private void write(HttpServletResponse response, int status, String msg, Object data) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status);
        body.put("msg", msg);
        body.put("data", data);
        response.setStatus(status);
        response.getWriter().write(JSON.toJSONString(body));
    }

    private int parseInt(String value, int defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
