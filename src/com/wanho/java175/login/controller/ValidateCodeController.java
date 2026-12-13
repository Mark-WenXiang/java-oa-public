package com.wanho.java175.login.controller;

import com.alibaba.fastjson.JSON;
import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.login.service.LoginService;
import com.wanho.java175.login.service.impl.LoginServiceImpl;
import com.wanho.java175.login.vo.AjaxResult;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.util.RedisUtil;


import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

/**
 * @program: sms-demo
 * @description:
 * @author: ChaoFei.Zhang
 * @version: 1.0
 * @create: 2022-10-20 17:13
 */
@WebServlet("/validateCode.do")
public class ValidateCodeController  extends HttpServlet {
    private LoginService loginService = new LoginServiceImpl();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        this.doGet(request, response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //获得用户手机号码
        String phone = request.getParameter("phone");
        String code = request.getParameter("code");
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        AjaxResult ajaxResult = new AjaxResult();
        if("".equals(phone)){
            ajaxResult.setStatus(504);
            ajaxResult.setMsg("手机号未填写！！！");
            String json = JSON.toJSONString(ajaxResult);
            out.print(json);
            out.flush();
            out.close();
            return;
        }
        //从内存redis 数据库中 获得当前手机号码 对应的验证码
        Map<String,String> smsMap = RedisUtil.get(phone);
        if (smsMap==null || smsMap.isEmpty() || !smsMap.get("code").equals(code)){
            ajaxResult.setStatus(503);
            ajaxResult.setMsg("短信验证码已失效或错误！！！");
        }else {
            User user = loginService.selectByUserPhone(phone);
            if(user==null){
                ajaxResult.setStatus(505);
                ajaxResult.setMsg("手机号错误！！！");
                String json = JSON.toJSONString(ajaxResult);
                out.print(json);
                out.flush();
                out.close();
                return;
            }
            HttpSession session = request.getSession();
            ajaxResult.setStatus(200);
            ajaxResult.setMsg("短信验证码有效！！！");
            session.setAttribute("user",user);
        }
        String json = JSON.toJSONString(ajaxResult);
        out.print(json);
        out.flush();
        out.close();
    }
}
