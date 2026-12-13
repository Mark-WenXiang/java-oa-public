package com.wanho.java175.processdetails.controller;

import lombok.extern.slf4j.Slf4j;
import com.wanho.java175.processdetails.pojo.ProApply;
import com.wanho.java175.processdetails.pojo.ProcessAudit;
import com.wanho.java175.processdetails.service.ProApplyService;
import com.wanho.java175.processdetails.service.ProcessAuditService;
import com.wanho.java175.processdetails.service.impl.ProApplyServiceImpl;
import com.wanho.java175.processdetails.service.impl.ProcessAuditServiceImpl;
import org.springframework.beans.BeanUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

@WebServlet("/ProcessAudit.do")
@Slf4j
public class ProcessAuditController extends HttpServlet {

    private ProcessAuditService processAuditService = (ProcessAuditService) new ProcessAuditServiceImpl();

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

    protected void processAuditList(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        List<ProcessAudit> processAuditList = processAuditService.selectAll();



        request.setAttribute("processAuditList",processAuditList);

        request.getRequestDispatcher("/processAudit.jsp").forward(request,response);

    }

    //同意申请
    protected void agrPro(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    //获取当前id
        String id = request.getParameter("id");
        //执行同意方法
        processAuditService.agrPro(id);
        //获取所有流程记录封装到list
        List<ProcessAudit> processAuditList = processAuditService.selectAll();

        request.setAttribute("processAuditList",processAuditList);

        request.getRequestDispatcher("/processAudit.jsp").forward(request,response);
//        response.sendRedirect(request.getContextPath()+"/ProcessAudit.do?method=processAuditList");

    }

    //拒绝申请
    protected void refPro(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String id = request.getParameter("id");
        System.out.println("dao"+id);

        processAuditService.refPro(id);
        //获取所有流程记录封装到list
        List<ProcessAudit> processAuditList = processAuditService.selectAll();

        request.setAttribute("processAuditList",processAuditList);

        request.getRequestDispatcher("/processAudit.jsp").forward(request,response);

    }
}
