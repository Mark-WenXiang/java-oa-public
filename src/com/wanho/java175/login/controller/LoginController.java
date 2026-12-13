package com.wanho.java175.login.controller;

import lombok.extern.slf4j.Slf4j;
import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.login.service.LoginService;
import com.wanho.java175.login.service.impl.LoginServiceImpl;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.util.LoginRateLimiter;
import com.wanho.java175.util.PasswordUtil;
import com.wanho.java175.util.ValidationUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

@WebServlet("/login.do")
@Slf4j
public class LoginController extends HttpServlet {

    private LoginService loginService = new LoginServiceImpl();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        this.doGet(request,response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //1.通过请求多一个参数 来实现  方法分发
        request.setCharacterEncoding("UTF-8");
        //方法名
        String method = request.getParameter("method");
        try {
            //根据方法名 获得 Method对象
            Method declaredMethod = this.getClass().getDeclaredMethod(method, HttpServletRequest.class, HttpServletResponse.class);
            //通过反射调用方法
            declaredMethod.invoke(this,request,response) ;
        } catch (NoSuchMethodException e) {
            log.error("操作异常", e);
            response.sendError(404,"请求的方法不存在");
        } catch (IllegalAccessException e) {
            log.error("操作异常", e);
            response.sendError(504,"方法访问受限");
        } catch (InvocationTargetException e) {
            log.error("操作异常", e);
            response.sendError(505,"方法执行异常，请稍后重试");
        }
    }
    protected void login(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String userid = request.getParameter("userid");
        String psd = request.getParameter("psd");

        if (ValidationUtils.isBlank(userid) || ValidationUtils.isBlank(psd)) {
            request.setAttribute("msg", "请输入账号和密码");
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            return;
        }
        userid = userid.trim();

        // 账号已被锁定（连续失败超限），直接拒绝
        if (LoginRateLimiter.isLocked(userid)) {
            request.setAttribute("msg", "登录失败次数过多，账号已锁定，请 " + LoginRateLimiter.LOCK_MINUTES + " 分钟后再试");
            request.getRequestDispatcher("/index.jsp").forward(request,response);
            return;
        }

        Login login = loginService.selectByUserId(userid,psd);
        //账号或密码错误（LoginServiceImpl 已完成 BCrypt 校验）
        if (login == null) {
            LoginRateLimiter.recordFailure(userid);
            String msg;
            if (LoginRateLimiter.isLocked(userid)) {
                msg = "登录失败次数过多，账号已锁定，请 " + LoginRateLimiter.LOCK_MINUTES + " 分钟后再试";
            } else {
                msg = "账号或密码错误，还可尝试 " + LoginRateLimiter.remainingAttempts(userid) + " 次";
            }
            request.setAttribute("msg",msg);
            request.getRequestDispatcher("/index.jsp").forward(request,response);
            return;
        }
        //账号密码正确，清除失败计数
        LoginRateLimiter.clear(userid);

        User user = loginService.selectPidByNow(userid);
        if (user == null) {
            request.setAttribute("msg", "账号资料不完整，请联系管理员");
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            return;
        }

        // 防会话固定：认证成功后轮换 Session ID，再写入登录态
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute("login",login);
        session.setAttribute("MyPositionID",user.getPositionid());

        response.sendRedirect(request.getContextPath()+"/index_all.jsp");

    }

    protected void update(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String userid = request.getParameter("userid");
        String psd = request.getParameter("psd");
        String repsd = request.getParameter("repsd");

        // 越权防护：仅允许通过短信验证（validateCode.do 写入 session.user）的用户重置本人账号密码
        HttpSession session = request.getSession();
        User smsUser = (User) session.getAttribute("user");
        if (smsUser == null || smsUser.getUserid() == null || !smsUser.getUserid().equals(userid)) {
            request.setAttribute("msg1", "请先通过短信验证后再重置密码");
            request.getRequestDispatcher("/getPswd.jsp").forward(request, response);
            return;
        }

        // 先校验，通过后再更新密码（原逻辑先 update 后校验，校验失败也会改密码）
        if (psd == null || "".equals(psd) || repsd == null || "".equals(repsd)) {
            request.setAttribute("msg1", "密码或确认密码未输入");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }
        if (!psd.equals(repsd)) {
            request.setAttribute("msg2", "两次密码输入不一致");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }

        Login login = new Login(userid, PasswordUtil.hash(psd), "0");
        loginService.update(login);
        // 重置成功后清除短信验证态，避免被重复使用
        session.removeAttribute("user");
        session.setAttribute("login", login);
        response.sendRedirect(request.getContextPath() + "/index.jsp");
    }

    protected void logout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/index.jsp");
    }


}