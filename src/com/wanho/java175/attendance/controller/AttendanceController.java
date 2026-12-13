package com.wanho.java175.attendance.controller;


import lombok.extern.slf4j.Slf4j;
import com.wanho.java175.attendance.pojo.Attendance;
import com.wanho.java175.attendance.service.AttendanceService;
import com.wanho.java175.attendance.service.impl.AttendanceServiceImpl;
import com.wanho.java175.login.pojo.Login;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@WebServlet("/attendance.do")
@Slf4j
public class AttendanceController extends HttpServlet {

    private AttendanceService attendanceService = new AttendanceServiceImpl();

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
        Login login = (Login) session.getAttribute("login");
        String userid = login.getUserid();

        List<Attendance>  myAttendance =  attendanceService.selectAllById(userid);


        request.setAttribute("myAttendance",myAttendance);

        request.getRequestDispatcher("/attendance.jsp").forward(request,response);


    }

    protected void addMorning(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Attendance attendance = new Attendance();

        //获得当前早上打卡的时间
        SimpleDateFormat df = new SimpleDateFormat("HH:mm:ss");
        Date nowTime = null;

        Date endMTime = null;
        Date startMTime = null;

        Date endTime = null;

        try {
            nowTime = df.parse(df.format(new Date()));

            //早上开始打卡时间
            startMTime = df.parse("07:30:00");
            //早上结束打卡时间
            endMTime = df.parse("09:30:00");
            //结束一天打开时间
            endTime = df.parse("12:30:00");

        } catch (ParseException e) {
            log.error("操作异常", e);
        }

        //判断今天时间是否超过九点半，实现什么功能
        //现在时间  之前  "09:30:00"   现在时间  之后  "12:30:00"
        if(nowTime.after(endMTime) && nowTime.before(endTime)){
            String msg =  "成功签到，但是今天你迟到了";
            request.setAttribute("msg",msg);
            attendance.setStates("1");
        }else if(endMTime.after(nowTime) && startMTime.before(nowTime)){
            String msg =  "成功签到";
            //获取部门对象数据提交给修改员工界面
            request.setAttribute("msg",msg);
            attendance.setStates("0");
        }else {
            String msg =  "不在签到时间内！！";
            boolean add = true;
            request.setAttribute("add",add);
            request.setAttribute("msg",msg);
            request.getRequestDispatcher("/attendance.do?method=allView").forward(request,response);
            return;
        }

        //获取当前日期的年月日时分
        Date date = new Date();
        java.sql.Date sDate = new java.sql.Date(date.getTime());
        Time  morningTime = new Time(sDate.getTime());

        //插入打卡日期两条数据
        attendance.setYmd(sDate);
        attendance.setMorning(morningTime);

        //获取登录id
        HttpSession session = request.getSession();
        Login login = (Login) session.getAttribute("login");
        String userid = login.getUserid();
        attendance.setUserid(userid);

        boolean add = attendanceService.addMorning(attendance);
        request.setAttribute("add",add);
        if(!add){
            String msgadd =  "今天已经签到成功！无法重复签到";
            request.setAttribute("msgadd",msgadd);
        }

        request.getRequestDispatcher("/attendance.do?method=allView").forward(request,response);

    }

    protected void addAfternoon(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Attendance attendance = new Attendance();

        //获得当前下午签退的的时间
        SimpleDateFormat df = new SimpleDateFormat("HH:mm:ss");
        Date nowTime = null;
        Date endATime = null;
        Date startATime = null;
        Date startTime = null;

        try {
            nowTime = df.parse(df.format(new Date()));

            //下午开始打卡时间
            startATime = df.parse("17:30:00");
            //下午结束打卡时间
            endATime = df.parse("22:30:00");
            //开启一天签退时间
            startTime = df.parse("16:30:00");

        } catch (ParseException e) {
            log.error("操作异常", e);
        }

        //获取当前日期的年月日时分
        Date date = new Date();
        java.sql.Date sDate = new java.sql.Date(date.getTime());
        Time  afternoonTime = new Time(sDate.getTime());

        //插入签退日期两条数据
        attendance.setYmd(sDate);
        attendance.setAfternoon(afternoonTime);
        //获取登录id
        HttpSession session = request.getSession();
        Login login = (Login) session.getAttribute("login");
        String userid = login.getUserid();
        attendance.setUserid(userid);


        List<Attendance> attendances = attendanceService.selectByTodayId(attendance);
        if (attendances.isEmpty()){
            String msgadd =  "请您先签到！！！";
            request.setAttribute("msgadd",msgadd);

            boolean add = false;
            request.setAttribute("add",add);

            request.getRequestDispatcher("/attendance.do?method=allView").forward(request,response);
            return;
        }

        //判断今天时间是否超过九点半，实现什么功能
        // "16:30:00" 之前  现在时间   现在时间  之前  "17:30:00"
        if(startTime.before(nowTime) && nowTime.before(startATime)){
            String msg =  "成功签退，但是今天你早退了";
            request.setAttribute("msg",msg);
            attendance.setStatesa("1");
               //        之前  "22:30:00"     "17:30:00"
        }else if(nowTime.before(endATime) && startATime.before(nowTime)){
            String msg =  "成功签退";
            //获取部门对象数据提交给修改员工界面
            request.setAttribute("msg",msg);
            attendance.setStatesa("0");
        }else {
            String msg =  "不在签退时间内！！";
            boolean add = true;
            request.setAttribute("add",add);
            request.setAttribute("msg",msg);
            request.getRequestDispatcher("/attendance.do?method=allView").forward(request,response);
            return;
        }

        boolean update = attendanceService.update(attendance);
        request.setAttribute("update",update);

        request.getRequestDispatcher("/attendance.do?method=allView").forward(request,response);



    }

}
