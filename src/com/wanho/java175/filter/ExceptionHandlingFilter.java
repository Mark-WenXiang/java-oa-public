package com.wanho.java175.filter;

import com.alibaba.fastjson.JSON;
import com.wanho.java175.audit.pojo.AuditLog;
import com.wanho.java175.audit.service.AuditLogService;
import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.util.AppException;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 统一请求日志与异常处理：页面请求转发错误页，AJAX 请求返回 JSON。
 */
@WebFilter("/*")
@Slf4j
public class ExceptionHandlingFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;

        if (isStaticResource(request.getRequestURI())) {
            chain.doFilter(req, resp);
            return;
        }

        long start = System.currentTimeMillis();
        try {
            chain.doFilter(req, resp);
        } catch (Throwable error) {
            handleError(request, response, error);
        } finally {
            logAccess(request, response, start);
        }
    }

    private void handleError(HttpServletRequest request, HttpServletResponse response, Throwable error)
            throws ServletException, IOException {
        int status = 500;
        String message = "系统繁忙，请稍后重试";
        if (error instanceof AppException) {
            AppException appError = (AppException) error;
            status = appError.getStatusCode();
            message = appError.getMessage();
        }

        log.error("请求处理异常 {} {} user={} ip={}", request.getMethod(), request.getRequestURI(),
                currentUser(request), clientIp(request), error);

        if (response.isCommitted()) {
            if (error instanceof ServletException) {
                throw (ServletException) error;
            }
            if (error instanceof IOException) {
                throw (IOException) error;
            }
            throw new ServletException(error);
        }

        if (wantsJson(request)) {
            response.reset();
            response.setStatus(status);
            response.setContentType("application/json;charset=UTF-8");
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("status", status);
            body.put("msg", message);
            response.getWriter().write(JSON.toJSONString(body));
            return;
        }

        request.setAttribute("errorStatus", status);
        request.setAttribute("errorMessage", message);
        try {
            request.getRequestDispatcher("/error.jsp").forward(request, response);
        } catch (Exception forwardError) {
            log.error("渲染错误页失败", forwardError);
            response.sendError(status, message);
        }
    }

    private void logAccess(HttpServletRequest request, HttpServletResponse response, long start) {
        long duration = System.currentTimeMillis() - start;
        String user = currentUser(request);
        String ip = clientIp(request);
        log.info("access {} {} status={} user={} ip={} duration={}ms",
                request.getMethod(), request.getRequestURI(), response.getStatus(), user, ip, duration);

        AuditLog auditLog = new AuditLog();
        auditLog.setUserid(user);
        auditLog.setMethod(request.getMethod());
        auditLog.setUri(request.getRequestURI());
        auditLog.setStatus(response.getStatus());
        auditLog.setDurationMs((int) Math.min(duration, Integer.MAX_VALUE));
        auditLog.setIp(ip);
        String userAgent = request.getHeader("User-Agent");
        if (userAgent != null && userAgent.length() > 255) {
            userAgent = userAgent.substring(0, 255);
        }
        auditLog.setUserAgent(userAgent);
        AuditLogService.record(auditLog);
    }

    private boolean wantsJson(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        String requestedWith = request.getHeader("X-Requested-With");
        return (accept != null && accept.toLowerCase(Locale.ROOT).contains("application/json"))
                || "XMLHttpRequest".equalsIgnoreCase(requestedWith);
    }

    private String currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return "-";
        }
        Object login = session.getAttribute("login");
        return login instanceof Login ? ((Login) login).getUserid() : "-";
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.trim().isEmpty()) {
            int comma = forwarded.indexOf(',');
            return (comma > 0 ? forwarded.substring(0, comma) : forwarded).trim();
        }
        return request.getRemoteAddr();
    }

    private boolean isStaticResource(String uri) {
        String path = uri.toLowerCase(Locale.ROOT);
        return path.endsWith(".css") || path.endsWith(".js")
                || path.endsWith(".png") || path.endsWith(".jpg") || path.endsWith(".jpeg")
                || path.endsWith(".gif") || path.endsWith(".svg") || path.endsWith(".ico")
                || path.endsWith(".woff") || path.endsWith(".woff2") || path.endsWith(".ttf")
                || path.endsWith(".eot") || path.endsWith(".otf") || path.endsWith(".map");
    }

    @Override
    public void destroy() {
    }
}
