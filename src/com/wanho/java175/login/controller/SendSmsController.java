package com.wanho.java175.login.controller;

import com.alibaba.fastjson.JSON;
import com.wanho.java175.login.vo.AjaxResult;
import com.wanho.java175.util.RedisUtil;
import com.wanho.java175.util.SmsUtil;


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
public class SendSmsController extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        this.doGet(request, response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Random random = new Random();
        //获得用户手机号码
        String phone = request.getParameter("phone");
        //随机数 验证码
        int i2 = random.nextInt(999999);
        String code = i2+"";
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        AjaxResult ajaxResult = new AjaxResult();
        ajaxResult.setStatus(200);
        ajaxResult.setMsg("验证码发送成功！！！");
        //发送短信 验证码
//        SmsUtil.sendValidateCode(phone,code);
        Map<String,String> smsCode = new HashMap<>(1);
        smsCode.put("code",code) ;
        //存储 到 内存redis 数据库中 5 分钟自动过期
        RedisUtil.set(phone,smsCode,5);
        ajaxResult.setData(smsCode);
        String json = JSON.toJSONString(ajaxResult);
        out.print(json);
        out.flush();
        out.close();
    }
}
