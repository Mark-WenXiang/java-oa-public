package com.wanho.java175.schedule.controller;

import lombok.extern.slf4j.Slf4j;
import com.wanho.java175.department.pojo.Department;
import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.schedule.pojo.Schedule;
import com.wanho.java175.schedule.service.ScheduleService;
import com.wanho.java175.schedule.service.impl.ScheduleServiceImpl;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.StrToSqlDate;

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

@WebServlet("/schedule.do")
@Slf4j
public class ScheduleController extends HttpServlet {
    private StrToSqlDate strToSqlDate = new StrToSqlDate();

    ScheduleService scheduleService = new ScheduleServiceImpl();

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

    protected void allView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //获取登录id
        HttpSession session = request.getSession();
        String loginUserid = ((Login) session.getAttribute("login")).getUserid();

        List<Schedule> scheduleList = scheduleService.selectAll(loginUserid);

        request.setAttribute("scheduleList",scheduleList);

        request.getRequestDispatcher("/all-schedule.jsp").forward(request,response);


    }


    protected void addSchedule(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Schedule schedule = new Schedule();
        java.sql.Date day =  strToSqlDate.strToDate(request.getParameter("daytime").substring(0,11));
        java.sql.Time time = strToSqlDate.strToTime(request.getParameter("daytime").substring(11));
        String title = request.getParameter("title");
        String cont = request.getParameter("cont");

        //获取登录id
        HttpSession session = request.getSession();
        String loginUserid = ((Login) session.getAttribute("login")).getUserid();

        //将值进行存储
        schedule.setUserid(loginUserid);schedule.setCont(cont);schedule.setDay(day);schedule.setTime(time);schedule.setTitle(title);

        //开始insert插入
        boolean add = scheduleService.add(schedule);




        request.getRequestDispatcher("/department.jsp").forward(request,response);

    }


}
