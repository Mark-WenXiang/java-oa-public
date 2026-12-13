package com.wanho.java175.wages.controller;

import lombok.extern.slf4j.Slf4j;
import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.user.pojo.Position;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.util.RequestUtil;
import com.wanho.java175.wages.pojo.Wages;
import com.wanho.java175.wages.service.WagesService;
import com.wanho.java175.wages.service.impl.WagesServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

@WebServlet("/wages.do")
@Slf4j
public class WagesController extends HttpServlet {

    private WagesService wagesService = new WagesServiceImpl();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        this.doGet(request,response);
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

    //查询基本工资
    protected void list(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //查询所有基本工资
        List<Wages> wagesList = wagesService.selectAll();

        request.setAttribute("wagesList", wagesList);
        request.getRequestDispatcher("/all-wages.jsp").forward(request,response);
    }

    //查询工资发放
    protected void payList(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //查询所有员工工资发放
        List<Wages> wagesList = wagesService.selectAllPay();

        request.setAttribute("wagesList", wagesList);
        request.getRequestDispatcher("/wages-details.jsp").forward(request,response);
    }

    //查询个人工资详情
    protected void myList(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //获取登录id
        HttpSession session = request.getSession();
        Login login = (Login) session.getAttribute("login");
        String loginUserid = login.getUserid();

        //查询个人工资发放
        List<Wages> wagesList = wagesService.selectById(loginUserid);

        request.setAttribute("wagesList", wagesList);
        request.getRequestDispatcher("/my-wages.jsp").forward(request,response);
    }

    //查询本月未支付工资员工
    protected void noPayWages(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //查询工资未支付员工
        List<Wages> wagesList = wagesService.selectNoPay();

        request.setAttribute("wagesList", wagesList);
        request.getRequestDispatcher("/wages-pay.jsp").forward(request,response);
    }

    //给员工支付工资
    protected void payWages(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String userid = request.getParameter("userid");

       //向发放工资表添加支付数据
       boolean i = wagesService.insertPay(userid);

       response.sendRedirect(request.getContextPath()+"/wages.do?method=noPayWages");
    }


    //查询要修改的员工基本工资
    protected void updateWagesView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String userid = request.getParameter("userid");

        List<Wages> wagesList = wagesService.selectMoney(userid);

        request.setAttribute("wagesList", wagesList);

        request.getRequestDispatcher("/update-wages.jsp").forward(request,response);

    }
    //修改员工基本工资
    protected void updateWages(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Wages wages = RequestUtil.parseRequest(request, Wages.class);


        wagesService.updateWages(wages);

        response.sendRedirect(request.getContextPath()+"/wages.do?method=list");


    }
}
