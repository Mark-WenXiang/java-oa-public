package com.wanho.java175.login.controller;

import com.alibaba.fastjson.JSON;
import com.wanho.java175.login.vo.AjaxResult;
import com.wanho.java175.util.RedisUtil;
import com.wanho.java175.util.SmsUtil;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@WebServlet("/send-sms.do")
@Slf4j
public class SendSmsController extends HttpServlet {
    private static final int CODE_EXPIRE_SECONDS = 5 * 60;
    private static final int SEND_LIMIT_SECONDS = 60;
    private static final String LIMIT_KEY_PREFIX = "sms:limit:";

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        this.doGet(request, response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        AjaxResult result = new AjaxResult();

        String phone = request.getParameter("phone");
        if (phone == null || phone.trim().isEmpty()) {
            result.setStatus(400);
            result.setMsg("手机号未填写");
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

        String limitKey = LIMIT_KEY_PREFIX + phone;
        if (RedisUtil.exists(limitKey)) {
            result.setStatus(429);
            result.setMsg("请求过于频繁，请稍后再试");
            writeJson(out, result);
            return;
        }

        String code = String.valueOf(100000 + new Random().nextInt(900000));
        boolean debug = SmsUtil.isDebugEnabled();
        if (!debug && !SmsUtil.sendValidateCode(phone, code)) {
            result.setStatus(503);
            result.setMsg("短信发送失败，请稍后重试");
            writeJson(out, result);
            return;
        }

        try {
            RedisUtil.set(phone, code, CODE_EXPIRE_SECONDS);
            RedisUtil.set(limitKey, "1", SEND_LIMIT_SECONDS);
        } catch (IllegalStateException e) {
            log.error("验证码写入 Redis 失败", e);
            result.setStatus(503);
            result.setMsg("短信服务暂不可用，请稍后重试");
            writeJson(out, result);
            return;
        }

        result.setStatus(200);
        result.setMsg("验证码发送成功");
        if (debug) {
            Map<String, String> data = new HashMap<>(1);
            data.put("code", code);
            result.setData(data);
        }
        writeJson(out, result);
    }

    private void writeJson(PrintWriter out, AjaxResult result) {
        out.print(JSON.toJSONString(result));
        out.flush();
        out.close();
    }
}
