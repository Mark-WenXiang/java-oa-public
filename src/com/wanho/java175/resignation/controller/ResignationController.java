package com.wanho.java175.resignation.controller;


import lombok.extern.slf4j.Slf4j;
import com.wanho.java175.resignation.pojo.Resignation;
import com.wanho.java175.resignation.service.ResignationService;
import com.wanho.java175.resignation.service.impl.ResignationServiceImpl;
import com.wanho.java175.resignation.vo.ResignationVo;
import com.wanho.java175.util.RequestUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

@WebServlet("/resignApplication.do")
@Slf4j
public class ResignationController extends HttpServlet {
    private ResignationService resignationService = new ResignationServiceImpl() ;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        this.doGet(request, response);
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

    protected void addView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException, InvocationTargetException, IllegalAccessException {
        //获取当前userid的username

        List<Resignation> resignationList = resignationService.insert();
        //username   set回去
        request.setAttribute("resignationList",resignationList);
        //跳转到 离职申请 页面
        request.getRequestDispatcher("/resignApplication.jsp").forward(request,response);
    }

    protected void add(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException, InvocationTargetException, IllegalAccessException {

        ResignationVo resignationVo = RequestUtil.parseRequest(request,ResignationVo.class);

        boolean insert = resignationService.insert(resignationVo);
        //跳转到 添加报销 页面
        request.getRequestDispatcher("/processCreate.jsp").forward(request,response);
    }
}
