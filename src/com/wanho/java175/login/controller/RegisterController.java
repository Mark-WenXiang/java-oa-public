package com.wanho.java175.login.controller;

import lombok.extern.slf4j.Slf4j;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wanho.java175.login.service.LoginService;
import com.wanho.java175.login.service.impl.LoginServiceImpl;
import com.wanho.java175.login.vo.AjaxResult;
import com.wanho.java175.user.pojo.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

@WebServlet("/RegisterController.do/*")
@Slf4j
public class RegisterController extends HttpServlet {
    private LoginService loginService = new LoginServiceImpl();
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        this.doGet(request, response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        //设置响应格式 json 及 编码
        response.setContentType("application/json;charset=UTF-8");
        //获得请求路径
        String requestURI = request.getRequestURI();
        // 使用 /  分割
        String[] splitAy = requestURI.split("/");
        // 获得 方法名  getbooks  addbook  delbook
        String method = splitAy[splitAy.length-1] ;
        try {
            //根据 方法名 获得 方法对象
            Method declaredMethod = this.getClass().getDeclaredMethod(method, HttpServletRequest.class, HttpServletResponse.class);
            //反射调用 方法  固定所有的方法的返回值类型都为 AjaxResult
            AjaxResult ajaxResult = (AjaxResult) declaredMethod.invoke(this,request,response);
            // 使用 jackson jar 对 java对象转成 json 字符串
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(ajaxResult) ;
            //获得字符输出流
            PrintWriter writer = response.getWriter();
            writer.print(json);
            //清空缓存
            writer.flush();
            //关闭流
            writer.close();
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            log.error("操作异常", e);
        }
    }

    protected AjaxResult selectuserid(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String phone = request.getParameter("phone") ;
        String userid = request.getParameter("userid");
        User user = loginService.selectByUserPhone(phone);
        return AjaxResult.builder().status(200).msg("查询用户列表成功").data(user).build() ;
    }

    }
