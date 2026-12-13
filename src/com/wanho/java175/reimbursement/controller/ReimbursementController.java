package com.wanho.java175.reimbursement.controller;

import lombok.extern.slf4j.Slf4j;
import com.wanho.java175.reimbursement.pojo.Reimbursement;
import com.wanho.java175.reimbursement.service.ReimbursementService;
import com.wanho.java175.reimbursement.service.impl.ReimbursementServiceImpl;
import com.wanho.java175.reimbursement.vo.ReimbursementVo;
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

@WebServlet("/expenseSubmit.do")
@Slf4j
public class ReimbursementController extends HttpServlet {
    private ReimbursementService reimbursementService = new ReimbursementServiceImpl() ;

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
        List<Reimbursement> reimbursementList = reimbursementService.insert();
        //username   set回去
        request.setAttribute("reimbursementList",reimbursementList);
        //跳转到 添加报销 页面
        request.getRequestDispatcher("/expenseSubmit.jsp").forward(request,response);
    }

    protected void add(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException, InvocationTargetException, IllegalAccessException {
        //获得所有的请求参数map  key:请求参数名  value:该参数名对应字符串数组  数组length=1
//        Map<String, String[]> parameterMap = request.getParameterMap();
        //自动填充同名属性  根据 map的key  与 pojo vo 的属性名相同的规则 进行自动赋值
//        ReimbursementVo reimbursementVo = new ReimbursementVo();
//        BeanUtils.populate(reimbursementVo,parameterMap);
//        boolean insert = reimbursementService.insert(reimbursementVo);
        ReimbursementVo reimbursementVo = RequestUtil.parseRequest(request,ReimbursementVo.class);
        boolean insert = reimbursementService.insert(reimbursementVo);
        //跳转到 添加报销 页面
        request.getRequestDispatcher("/expenseSubmit.jsp").forward(request,response);
    }
}
