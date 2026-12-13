package com.wanho.java175.audit.controller;

import com.wanho.java175.audit.pojo.AuditLog;
import com.wanho.java175.audit.service.AuditLogService;
import com.wanho.java175.util.PageResult;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

@WebServlet("/auditLog.do")
@Slf4j
public class AuditLogController extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        this.doGet(request, response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String method = request.getParameter("method");
        if (method == null || method.trim().isEmpty()) {
            method = "list";
        }
        try {
            Method declaredMethod = getClass().getDeclaredMethod(method, HttpServletRequest.class, HttpServletResponse.class);
            declaredMethod.invoke(this, request, response);
        } catch (NoSuchMethodException e) {
            response.sendError(404, "请求的方法不存在");
        } catch (IllegalAccessException e) {
            response.sendError(403, "方法访问受限");
        } catch (InvocationTargetException e) {
            log.error("审计日志操作异常", e.getCause());
            response.sendError(500, "审计日志操作异常");
        }
    }

    protected void list(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String positionId = session == null ? null : (String) session.getAttribute("MyPositionID");
        if (!"1".equals(positionId)) {
            response.sendError(403, "无权访问审计日志");
            return;
        }

        int pageNo = parseInt(request.getParameter("pageNo"), 1);
        int pageSize = parseInt(request.getParameter("pageSize"), 20);
        PageResult<AuditLog> page = AuditLogService.queryPage(pageNo, pageSize);

        request.setAttribute("page", page);
        request.setAttribute("pageBaseUrl", request.getContextPath() + "/auditLog.do?method=list");
        request.getRequestDispatcher("/audit-log.jsp").forward(request, response);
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
