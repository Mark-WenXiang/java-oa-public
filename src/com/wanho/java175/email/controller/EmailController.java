package com.wanho.java175.email.controller;

import lombok.extern.slf4j.Slf4j;
import com.wanho.java175.email.pojo.Email;
import com.wanho.java175.email.service.EmailService;
import com.wanho.java175.email.service.impl.EmailServiceImpl;
import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.util.RequestUtil;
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

@WebServlet("/email.do")
@Slf4j
public class EmailController extends HttpServlet {

    private EmailService emailService = new EmailServiceImpl();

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
        HttpSession session = request.getSession();Login login = (Login) session.getAttribute("login");
        String userid = login.getUserid();

        //根据方法查询出本登录员工的email
        List<Email> emailList = emailService.selectEmailById(userid);

        //查询员工当前未读数据
        Email email = emailService.selectEmailNoRead(userid);
        int noRead = email.getNoRead();
        request.setAttribute("noRead",noRead);

        if (emailList.isEmpty()){
            boolean isEmpty = true;
            request.setAttribute("isEmpty",isEmpty);
            request.getRequestDispatcher("/mailbox.jsp").forward(request,response);
            return;
        }

        request.setAttribute("emailList",emailList);

        request.getRequestDispatcher("/mailbox.jsp").forward(request,response);

    }

    protected void search(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        HttpSession session = request.getSession();Login login = (Login) session.getAttribute("login");
        String userid = login.getUserid();

        String sch = request.getParameter("sch");
        List<Email> emailList = emailService.selectSearch(sch,userid);

        //查询员工当前未读数据
        Email email = emailService.selectEmailNoRead(userid);
        int noRead = email.getNoRead();
        request.setAttribute("noRead",noRead);

        if (emailList.isEmpty()){
            boolean noSch = true;
            request.setAttribute("noSch",noSch);
            request.getRequestDispatcher("/mailbox.jsp").forward(request,response);
            return;
        }

        request.setAttribute("emailList",emailList);
        request.getRequestDispatcher("/mailbox.jsp").forward(request,response);

    }

    protected void sendEmailView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //获取登录id
        HttpSession session = request.getSession();Login login = (Login) session.getAttribute("login");
        String userid = login.getUserid();
        //查询员工当前未读数据
        Email email11 = emailService.selectEmailNoRead(userid);
        int noRead = email11.getNoRead();
        request.setAttribute("noRead",noRead);

        String getemail =request.getParameter("getemail");
        if( getemail!=null){
                if(!getemail.equals("") ){
                    request.setAttribute("getemail",getemail);
                }
         }

        String id = request.getParameter("emailid");
        if( id!=null) {
            if (!getemail.equals("")) {
                long emailid = Integer.valueOf(id);
                request.setAttribute("emailid", emailid);
            }
        }

        request.getRequestDispatcher("mail_sent.jsp").forward(request,response);


    }



    protected void sendEmail(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //获取登录id
        HttpSession session = request.getSession();Login login = (Login) session.getAttribute("login");
        String userid = login.getUserid();
        //查询员工当前未读数据
        Email email11 = emailService.selectEmailNoRead(userid);
        int noRead = email11.getNoRead();
        request.setAttribute("noRead",noRead);



        //根据方法查询出本登录员工的email
        Email myEmail = emailService.selectMyEmail(userid);
        String setmail = myEmail.getSetmail();

        Email email = RequestUtil.parseRequest(request, Email.class);

        //首先查询是否有人存在
        List<User> emailList = emailService.selectGetEmail(email.getGetemail());

        if(emailList.isEmpty()){
            request.setAttribute("msg","不存在此邮箱！！");
            request.getRequestDispatcher("mail_sent.jsp").forward(request,response);
            return;
        }

        java.sql.Date createday= new java.sql.Date(new java.util.Date().getTime());
        java.sql.Time createtime= new java.sql.Time(new java.util.Date().getTime());
        email.setCreatetime(createtime);email.setCreateday(createday);
        email.setStates("0");email.setSetmail(setmail);

        boolean send = emailService.sendEmail(email);

        if(!send){
            request.setAttribute("msg","发送邮件失败，请重新发送！");
            request.getRequestDispatcher("mail_sent.jsp").forward(request,response);
            return;
        }

        request.setAttribute("msg","发送成功！！");
        request.getRequestDispatcher("mail_sent.jsp").forward(request,response);

    }

    protected void mailDetail(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {


        Email email = RequestUtil.parseRequest(request, Email.class);

        if(email.getStates().equals("0")){
            boolean updateStates = emailService.updateStates(email.getEmailid());
        }

        List<User> users = emailService.selectGetEmail(email.getSetmail());
        String username = users.get(0).getUsername();

        request.setAttribute("username",username);

        //获取登录id
        HttpSession session = request.getSession();Login login = (Login) session.getAttribute("login");
        String userid = login.getUserid();
        //查询员工当前未读数据
        Email email11 = emailService.selectEmailNoRead(userid);
        int noRead = email11.getNoRead();
        request.setAttribute("noRead",noRead);

        request.setAttribute("email",email);
        request.getRequestDispatcher("mail_detail.jsp").forward(request,response);

    }

    protected void delMail(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //获取登录id
        HttpSession session = request.getSession();Login login = (Login) session.getAttribute("login");
        String userid = login.getUserid();

        //查询员工当前删除数据多少
        Email email = emailService.selectEmailDel(userid);
        int del = email.getNoRead();
        request.setAttribute("del",del);
        //查询员工当前未读数据
        Email email11 = emailService.selectEmailNoRead(userid);
        int noRead = email11.getNoRead();
        request.setAttribute("noRead",noRead);

        List<Email> emailList = emailService.selectDelEmailById(userid);
        if (emailList.isEmpty()){
            boolean isEmpty = true;
            request.setAttribute("isEmpty",isEmpty);
            request.getRequestDispatcher("maildelbox.jsp").forward(request,response);
            return;
        }

        request.setAttribute("emailList",emailList);
        request.getRequestDispatcher("maildelbox.jsp").forward(request,response);

    }

    protected void delF(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
      String  id = request.getParameter("emailid");
      long emailid = Integer.parseInt(id);

     boolean del =  emailService.delF(emailid);

        request.getRequestDispatcher("/email.do?method=allView").forward(request,response);


    }


}
