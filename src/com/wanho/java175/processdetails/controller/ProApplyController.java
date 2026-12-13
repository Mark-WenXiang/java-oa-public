package com.wanho.java175.processdetails.controller;

import lombok.extern.slf4j.Slf4j;
import com.wanho.java175.department.pojo.Department;
import com.wanho.java175.department.service.DepartmentService;
import com.wanho.java175.department.service.impl.DepartmentServiceImpl;
import com.wanho.java175.processdetails.pojo.ProApply;
import com.wanho.java175.processdetails.service.ProApplyService;
import com.wanho.java175.processdetails.service.impl.ProApplyServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

@WebServlet("/ProApply.do")
@Slf4j
public class ProApplyController extends HttpServlet {

//    private DepartmentService departmentService = (DepartmentService) new DepartmentServiceImpl();
    private ProApplyService proApplyService = (ProApplyService) new ProApplyServiceImpl();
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

    protected void proAppplyList(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        List<ProApply> proApplyList = proApplyService.selectAll();

        System.out.println(proApplyList);

        request.setAttribute("proApplyList",proApplyList);

        request.getRequestDispatcher("/processApplyV1.jsp").forward(request,response);

    }



}
