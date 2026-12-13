package com.wanho.java175.process.controller;

import lombok.extern.slf4j.Slf4j;
import com.wanho.java175.process.pojo.Processdetails;
import com.wanho.java175.process.service.ProcessService;
import com.wanho.java175.process.service.impl.ProcessServiceImpl;
import org.apache.commons.beanutils.ConvertUtils;
import org.apache.commons.beanutils.converters.DateConverter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Date;
import java.util.List;

@WebServlet("/process.do")
@Slf4j
public class ProcessController extends HttpServlet {

    private ProcessService proposeService = new ProcessServiceImpl();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        this.doGet(request,response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            String method = request.getParameter("method");
            Method m = this.getClass().getDeclaredMethod(method, HttpServletRequest.class, HttpServletResponse.class);
            m.invoke(this,request,response) ;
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

    protected void list(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        DateConverter converter = new DateConverter();
        converter.setPattern(new String("yyyy-MM-dd"));
        ConvertUtils.register(converter, Date.class);
 
        List<Processdetails> processdetailsList = proposeService.selectAll();
        HttpSession session = request.getSession();
        session.setAttribute("processdetailsList",processdetailsList);
        request.getRequestDispatcher("/processAudit.jsp").forward(request,response);
    }

}
