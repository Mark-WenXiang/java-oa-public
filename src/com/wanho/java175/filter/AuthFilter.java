package com.wanho.java175.filter;

import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.user.pojo.User;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@WebFilter(filterName = "AuthFilter",urlPatterns = {"/*","*.do"})
public class AuthFilter implements Filter {
    private List<String> List = new ArrayList<>();
    private List<String> depList = new ArrayList<>();

    public void destroy() {
    }

    //在此处添加只允许员工查看的页面
    public AuthFilter(){
        List.add("/user.do?method=userList");
        List.add("/user.do?method=mySelectById");


    }


    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain) throws ServletException, IOException {
        //向下转型
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;

        String uri = request.getRequestURI();// 获得请求路径
        if (isStaticResource(uri)) {// 静态资源直接放行
            chain.doFilter(req, resp);
            return;
        }

        String requestURI =  request.getRequestURI();
        requestURI = requestURI.replace(request.getContextPath(),"");
        if("/index.jsp".equals(requestURI)||"/login.do".equals(requestURI)||"/validateCode.do".equals(requestURI)||"/send-sms.do".equals(requestURI)||"/getPswd.jsp".equals(requestURI)||"/register.jsp".equals(requestURI)){
            chain.doFilter(request,response);
            return;
        }
        //1.获得session
        HttpSession session = request.getSession();
        //2.获得session中 Login 的 key
        Login login = (Login)session.getAttribute("login");
        //3.判断key是否为空
        if(login == null){
            if (requestURI.startsWith("/api/")) {
                response.setStatus(401);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"status\":401,\"msg\":\"未登录\"}");
                return;
            }
            //为空 跳转到登录
            response.sendRedirect(request.getContextPath()+"/index.jsp");
            return;
        }

        // API 登录后统一放行，细分权限由 ApiServlet 判断
        if (requestURI.startsWith("/api/")) {
            chain.doFilter(req, resp);
            return;
        }

        // 项目模块登录后可访问，新增/修改/删除由 ProjectController 校验角色
        if (requestURI.equals("/project.do")) {
            chain.doFilter(req, resp);
            return;
        }

        //获取session中user的key
        User user = (User)session.getAttribute("user");
        //主界面全部可看
        if(requestURI.equals("/index_all.jsp")||requestURI.equals("/index_v1.jsp")||requestURI.equals("/home.jsp")){
            chain.doFilter(req,resp);
            return;
        }

        String MyPositionID = (String) session.getAttribute("MyPositionID");

        if ("1".equals(MyPositionID)){
            chain.doFilter(req,resp);
            return;
        }

        requestURI=requestURI+"?method="+request.getParameter("method");
        //员工只有查询权限
        for (String list: List) {
            if(requestURI.equals(list)){
                chain.doFilter(req, resp);
                return;
            }
        }


        request.getRequestDispatcher("/404.html").forward(request,response);

    }

    public void init(FilterConfig config) throws ServletException {

    }

    private boolean isStaticResource(String uri) {
        String path = uri.toLowerCase(Locale.ROOT);
        return path.endsWith(".css") || path.endsWith(".js")
                || path.endsWith(".png") || path.endsWith(".jpg") || path.endsWith(".jpeg")
                || path.endsWith(".gif") || path.endsWith(".svg") || path.endsWith(".ico")
                || path.endsWith(".woff") || path.endsWith(".woff2") || path.endsWith(".ttf")
                || path.endsWith(".eot") || path.endsWith(".otf") || path.endsWith(".map");
    }

}
