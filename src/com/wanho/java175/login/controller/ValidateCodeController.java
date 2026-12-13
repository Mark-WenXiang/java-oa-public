package com.wanho.java175.login.controller;

import com.alibaba.fastjson.JSON;
import com.wanho.java175.login.service.LoginService;
import com.wanho.java175.login.service.impl.LoginServiceImpl;
import com.wanho.java175.login.vo.AjaxResult;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/validateCode.do")
@Slf4j
public class ValidateCodeController extends HttpServlet {
    private static final int MAX_FAILURES = 5;
    private static final int FAIL_WINDOW_SECONDS = 5 * 60;
    private static final String FAIL_KEY_PREFIX = "sms:fail:";

    private LoginService loginService = new LoginServiceImpl();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        this.doGet(request, response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        AjaxResult result = new AjaxResult();

        String phone = request.getParameter("phone");
        String code = request.getParameter("code");
        if (phone == null || phone.trim().isEmpty() || code == null || code.trim().isEmpty()) {
            result.setStatus(400);
            result.setMsg("手机号或验证码未填写");
            writeJson(out, result);
            return;
        }
        phone = phone.trim();

        if (!RedisUtil.isAvailable()) {
            result.setStatus(503);
            result.setMsg("短信服务暂不可用，请稍后重试");
            writeJson(out, result);
            return;
        }

        String stored = RedisUtil.get(phone);
        if (stored == null || !stored.equals(code.trim())) {
            recordFailure(phone);
            result.setStatus(503);
            result.setMsg("短信验证码已失效或错误");
            writeJson(out, result);
            return;
        }

        User user = loginService.selectByUserPhone(phone);
        if (user == null) {
            result.setStatus(505);
            result.setMsg("手机号错误");
            writeJson(out, result);
            return;
        }

        // 验证码一次性使用；验证成功后清除失败计数
        RedisUtil.delete(phone);
        RedisUtil.delete(FAIL_KEY_PREFIX + phone);

        // 防会话固定：验证通过后轮换 Session ID 再写入待重置用户
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute("user", user);

        result.setStatus(200);
        result.setMsg("短信验证码有效");
        writeJson(out, result);
    }

    private void recordFailure(String phone) {
        String failKey = FAIL_KEY_PREFIX + phone;
        int failures = RedisUtil.getInt(failKey, 0) + 1;
        try {
            RedisUtil.setInt(failKey, failures, FAIL_WINDOW_SECONDS);
            if (failures >= MAX_FAILURES) {
                RedisUtil.delete(phone);
            }
        } catch (IllegalStateException e) {
            log.warn("记录短信验证失败次数失败: {}", e.toString());
        }
    }

    private void writeJson(PrintWriter out, AjaxResult result) {
        out.print(JSON.toJSONString(result));
        out.flush();
        out.close();
    }
}
