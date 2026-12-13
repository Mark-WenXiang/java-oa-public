package com.wanho.java175.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * 阻断反射分发中的危险方法名（如 method=doGet 造成无限递归）。
 */
@WebFilter("*.do")
public class DispatchGuardFilter implements Filter {
    private static final Set<String> BLOCKED = new HashSet<>(Arrays.asList(
            "doget", "dopost", "doput", "dodelete", "service", "init", "destroy"));

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String method = httpRequest.getParameter("method");
        if (method != null && BLOCKED.contains(method.toLowerCase(Locale.ROOT))) {
            ((HttpServletResponse) response).sendError(HttpServletResponse.SC_BAD_REQUEST, "非法的方法名");
            return;
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
