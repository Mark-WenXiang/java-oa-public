package com.wanho.java175.propose.controller;

import lombok.extern.slf4j.Slf4j;
import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.propose.pojo.Propose;
import com.wanho.java175.propose.service.ProposeService;
import com.wanho.java175.propose.service.impl.ProposeServiceImpl;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.user.service.UserService;
import com.wanho.java175.user.service.impl.UserServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.Date;
import java.util.List;

/**
 * @author: 杨光
 */
@WebServlet("/propose.do")
@Slf4j
public class ProposeController extends HttpServlet {

    private ProposeService proposeService = new ProposeServiceImpl();
    private UserService userService = new UserServiceImpl();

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

    protected void proposeList(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //查询所有意见
        List<Propose> proposeList = proposeService.selectAll();

        request.setAttribute("proposeList",proposeList);

        request.getRequestDispatcher("/faq.jsp").forward(request,response);

    }

    //只有部门经理以及总经理才可以查看此页面
    protected void auditList(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //接受index_all页面中的auditStates值
        String auditStates = request.getParameter("auditStates");

//      接收当前登录人的userid
        HttpSession session = request.getSession();
        Login login = (Login) session.getAttribute("login");

        if (login == null){
            return;
        }
        String loginUserid = login.getUserid();


        //查询发送给自己的意见意见
        List<Propose> proposeAuditList = proposeService.selectNoStates(auditStates,loginUserid);


        request.setAttribute("proposeAuditList",proposeAuditList);

        request.getRequestDispatcher("/audit.jsp").forward(request,response);

    }

    protected void updatestates(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //首先获取接受到的states状态值
        String states = request.getParameter("states");
        String proposeidv = request.getParameter("proposeid");
        int proposeid = Integer.parseInt(proposeidv);

        //改变状态值
        proposeService.updateStates(states,proposeid);


        request.getRequestDispatcher("/audit.jsp").forward(request,response);

    }

    protected void adviceList(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //首先去取 收件人信息List 值
        List<Propose> managerList = proposeService.selectManager();

        request.setAttribute("managerList",managerList);

        request.getRequestDispatcher("/advice.jsp").forward(request,response);

    }


    protected void addpropose(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //获得当前的setuserid
        HttpSession session = request.getSession();
        Login login = (Login) session.getAttribute("login");
        String setuserid = login.getUserid();

        //获取从上个页面传输来的三个值
        String getuserid = request.getParameter("getuserid");
        String title = request.getParameter("title");
        String cont = request.getParameter("cont");
        //获取当前日期
        Date createtime= new java.sql.Date(new java.util.Date().getTime());

        Propose propose = new Propose();
        propose.setSetuserid(setuserid);
        propose.setCreatetime(createtime);
        propose.setGetuserid(getuserid);
        propose.setTitle(title);
        propose.setCont(cont);


        //首先去取 收件人信息List 值
        boolean addpropose = proposeService.addpropose(propose);


        request.getRequestDispatcher("/advice.jsp").forward(request,response);


    }

}
