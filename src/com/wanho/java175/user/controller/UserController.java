package com.wanho.java175.user.controller;


import lombok.extern.slf4j.Slf4j;
import com.wanho.java175.department.dao.impl.DepartmentDaoImpl;
import com.wanho.java175.department.pojo.Department;
import com.wanho.java175.department.service.DepartmentService;
import com.wanho.java175.department.service.impl.DepartmentServiceImpl;

import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.login.service.LoginService;
import com.wanho.java175.login.service.impl.LoginServiceImpl;
import com.wanho.java175.user.pojo.Position;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.user.service.PositionService;
import com.wanho.java175.user.service.UserService;
import com.wanho.java175.user.service.impl.PositionServiceImpl;
import com.wanho.java175.user.service.impl.UserServiceImpl;
import com.wanho.java175.util.PageResult;
import com.wanho.java175.util.PasswordUtil;
import com.wanho.java175.util.RequestUtil;
import com.wanho.java175.util.ValidationUtils;
import com.wanho.java175.wages.pojo.Wages;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileUploadException;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

@WebServlet("/user.do")
@Slf4j
public class UserController extends HttpServlet {
    private UserService userService =  new UserServiceImpl();
    private PositionService positionService = new PositionServiceImpl();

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

    //查询所有员工信息
    protected void userList(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        showUserPage(request, response, request.getParameter("sch"), request.getParameter("pageNo"), "userList");
    }

    //员工查询个人信息
    protected void mySelectById(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //获取登录id
        HttpSession session = request.getSession();
        Login login = (Login) session.getAttribute("login");
        String loginUserid = login.getUserid();
        System.out.println(loginUserid);

        //通过员工编号查询基本工资
        Wages wages = userService.selWages(loginUserid);

        //通过员工编号查询员工
        User user = userService.userSelectById(loginUserid);
        System.out.println(user);

        request.setAttribute("user",user);
        request.setAttribute("wages",wages);
        request.getRequestDispatcher("/my-userview.jsp").forward(request,response);

    }

    //老板查询个人信息
    protected void userSelectById(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //通过员工编号查询员工
        String userid = request.getParameter("userid");

        //修改成一个新的方法
        User userSelectByIdList = userService.userSelectById(userid);

        //通过员工编号查询基本工资
        Wages wages = userService.selWages(userid);

        request.setAttribute("userSelectByIdList",userSelectByIdList);
        request.setAttribute("wages",wages);

        request.getRequestDispatcher("/boss-userview.jsp").forward(request,response);

    }

    //老板查询修改员工信息
    protected void userUpdateView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

            //通过员工编号查询员工
            String userid = request.getParameter("userid");
            User user = userService.selectOne(userid);

            //通过员工编号查询基本工资
             Wages wages = userService.selWages(userid);

            if(wages!=null){

                user.setMoney(wages.getMoney());
            }else {
                user.setMoney(0);
            }

            //查询所有部门
            List<Department> departmentList = userService.selAllDepartment();

            //查询所有职位
            List<Position> positionList = positionService.selectAll();


            //将获取到的数据提交给修改员工界面
            request.setAttribute("user",user);
            request.setAttribute("departmentList",departmentList);
            request.setAttribute("positionList",positionList);
            request.getRequestDispatcher("/boss-update-user.jsp").forward(request,response);

    }

    //员工修改查询个人信息
    protected void myUpdateView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //获取登录id
        HttpSession session = request.getSession();
        Login login = (Login) session.getAttribute("login");
        String loginUserid = login.getUserid();

        //获取updateMsg值
        String updateMsg = (String) session.getAttribute("updateMsg");

        User user = userService.userSelectById(loginUserid);

        //将获取到的数据提交给修改个人界面
        request.setAttribute("user",user);
        request.setAttribute("updateMsg",updateMsg);

        //清空addMsg值
        session.setAttribute("updateMsg","");

        request.getRequestDispatcher("/my-update-user.jsp").forward(request,response);

    }

    //老板修改员工
    protected void userUpdate(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        User user = RequestUtil.parseRequest(request, User.class);

        //通过职位和部门查询员工
        User user1 = userService.selectPos(user.getPositionid(),user.getDepartmentid());

        //判断该部门经理是否存在
        if(user1!=null && user.getPositionid().equals("2") && user.getUserid()!=user1.getUserid()){
            //存在 之前经理部门加入待定
            userService.updateDepartment(user1.getUserid());

            userService.bossUpdate(user);
            userService.updateWages(user);
            response.sendRedirect(request.getContextPath()+"/user.do?method=userList");
        }else {
            //不存在 直接修改
            userService.bossUpdate(user);
            userService.updateWages(user);
            response.sendRedirect(request.getContextPath()+"/user.do?method=userList");
        }


    }

    //员工修改个人
    protected void myUpdate(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //获取登录id
        HttpSession session = request.getSession();
        Login login = (Login) session.getAttribute("login");
        String loginUserid = login.getUserid();

        //检查是否符合文件上传要求
        boolean isMultipart = ServletFileUpload.isMultipartContent(request);
        if(!isMultipart){
            response.sendError(500,"头像不符合文件上传要求");
            return;
        }

        //创建封装用户对象
        User user = new User();

        user.setUserid(loginUserid);
        //tomcat 路径
        String realPath = request.getServletContext().getRealPath("/upload");
        try {
            // 创建硬盘工厂
            DiskFileItemFactory factory = new DiskFileItemFactory();

            // 使用工厂 创建 ServletFileUpload组件
            ServletFileUpload upload = new ServletFileUpload(factory);

            // 解析请求
            List<FileItem> items = upload.parseRequest(request);

            // 循环所有请求
            Iterator<FileItem> iter = items.iterator();
            while (iter.hasNext()) {
                FileItem item = iter.next();
                //判断是否为表单普通控件  除了  input type="file"的控件
                if (item.isFormField()) {
                    String name = item.getFieldName();
                    String value = item.getString("UTF-8");


                    if ("username".equals(name)) {
                        //用户姓名属性赋值
                        user.setUsername(value);
                    }

                    if ("sex".equals(name)) {
                        //用户性别属性赋值
                        user.setSex(value);
                    }



                    if ("email".equals(name)) {
                        //用户邮箱属性赋值
                        user.setEmail(value);
                    }

                    if ("introduce".equals(name)) {
                        //用户简介属性赋值
                        user.setIntroduce(value);
                    }

                    if ("phone".equals(name)) {
                        //用户手机号属性赋值
                        user.setPhone(value);
                    }

                    if ("newPsd".equals(name)) {
                        //空值表示不修改密码
                        if (value != null && !value.isEmpty()) {
                            login.setPsd(PasswordUtil.hash(value));
                        }
                    }


                } else {//上传控件  实现文件上传
                    //图片名
                    String fileName = item.getName();

                        //防止图片命名冲突 覆盖
                        fileName = UUID.randomUUID().toString() + fileName.substring(fileName.indexOf("."));
                        File file = new File(realPath, fileName);
                        item.write(file);
                        String url = file.getName();
                        user.setPic(url);


                }
            }

            //通过邮箱查询员工
            User user1 = userService.selectEmail(user.getEmail());

            //通过电话号码查询员工
            User user2 = userService.selectPhone(user.getPhone());

            if (user1!=null && !(user1.getUserid()).equals(loginUserid) ){

                //传updateMsg值
                session.setAttribute("updateMsg","该邮箱已被注册！！!");
                response.sendRedirect(request.getContextPath()+"/user.do?method=myUpdateView");

            }else if(user2!=null && !(user2.getUserid()).equals(loginUserid)) {

                //传updateMsg值
                session.setAttribute("updateMsg","该号码已被使用！！!");
                response.sendRedirect(request.getContextPath()+"/user.do?method=myUpdateView");

            }else {

                //修改密码
                userService.updateLogin(login);

                //修改个人基本信息
                userService.myUpdate(user);

                //修改个人头像
                userService.updateImg(user);

                response.sendRedirect(request.getContextPath()+"/user.do?method=mySelectById");
            }

        } catch (FileUploadException e) {
            log.error("操作异常", e);
        } catch (Exception e) {
            log.error("操作异常", e);
        }


    }

    //跳转到添加员工页面
    protected void toAddView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //获取addMsg值
        HttpSession session = request.getSession();

        String addMsg = (String) session.getAttribute("addMsg");
        //查询所有部门
        List<Department> departmentList = userService.selAllDepartment();


        //查询所有职位
        List<Position> positionList = positionService.selectAll();

        if (addMsg!=null){
            if (addMsg.equals("该员工编号已被使用！！!")||addMsg.equals("该邮箱已被注册！！!")||addMsg.equals("该号码已被使用！！!")||addMsg.equals("请选择性别！！！")){


                request.setAttribute("addMsg",addMsg);
                User user = (User) session.getAttribute("user");
                //清空addMsg值
                session.setAttribute("addMsg","");

                request.setAttribute("user",user);

                //清空user值
                User user1 = new User();
                session.setAttribute("user",user1);


                //将获取到的数据提交给添加员工界面
                request.setAttribute("departmentList",departmentList);
                request.setAttribute("positionList",positionList);
                request.getRequestDispatcher("/add-user.jsp").forward(request,response);
            }else {

                request.setAttribute("addMsg",addMsg);
                //将获取到的数据提交给添加员工界面
                request.setAttribute("departmentList",departmentList);
                request.setAttribute("positionList",positionList);
                request.getRequestDispatcher("/add-user.jsp").forward(request,response);

            }
        }else {

            request.setAttribute("addMsg",addMsg);
            //将获取到的数据提交给添加员工界面
            request.setAttribute("departmentList",departmentList);
            request.setAttribute("positionList",positionList);
            request.getRequestDispatcher("/add-user.jsp").forward(request,response);
        }


    }

    //添加员工
    protected void add(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //检查是否符合文件上传要求
        boolean isMultipart = ServletFileUpload.isMultipartContent(request);
        if(!isMultipart){
            response.sendError(500,"不符合文件上传要求");
            return;
        }

        //创建封装用户对象
        User user = new User();

        //创建封装登录对象
        Login login = new Login();

        //tomcat 路径
        String realPath = request.getServletContext().getRealPath("/upload");
        try {
            // 创建硬盘工厂
            DiskFileItemFactory factory = new DiskFileItemFactory();

            // 使用工厂 创建 ServletFileUpload组件
            ServletFileUpload upload = new ServletFileUpload(factory);

            // 解析请求
            List<FileItem> items = upload.parseRequest(request);

            // 循环所有请求
            Iterator<FileItem> iter = items.iterator();
            while (iter.hasNext()) {
                FileItem item = iter.next();

                //判断是否为表单普通控件  除了  input type="file"的控件
                if (item.isFormField()) {
                    String name = item.getFieldName();
                    String value = item.getString("UTF-8");
                    //控件名 name="userid"
                    if ("userid".equals(name)) {
                        //用户id属性赋值
                        user.setUserid(value);
                    }

                    if ("username".equals(name)) {
                        //用户姓名属性赋值
                        user.setUsername(value);
                    }

                    if ("sex".equals(name)) {
                        //用户性别属性赋值
                        user.setSex(value);
                    }

                    if ("departmentid".equals(name)) {
                        //用户部门属性赋值
                        user.setDepartmentid(value);
                    }

                    if ("positionid".equals(name)) {
                        //用户职位属性赋值
                        user.setPositionid(value);
                    }

                    if ("email".equals(name)) {
                        //用户邮箱属性赋值
                        user.setEmail(value);
                    }

                    if ("introduce".equals(name)) {
                        //用户简介属性赋值
                        user.setIntroduce(value);
                    }

                    if ("phone".equals(name)) {
                        //用户手机号属性赋值
                        user.setPhone(value);
                    }

                    if ("psd".equals(name)) {
                        //用户密码属性赋值
                        login.setPsd(value == null || value.isEmpty() ? null : PasswordUtil.hash(value));
                    }

                    if("money".equals(name)){
                        //用户基本工资赋值
                        user.setMoney(Integer.parseInt(value));
                    }


                } else {//上传控件  实现文件上传
                    //图片名
                    String fileName = item.getName();

                    //防止图片命名冲突 覆盖
                    fileName = UUID.randomUUID().toString() + fileName.substring(fileName.indexOf("."));
                    File file = new File(realPath, fileName);
                    item.write(file);
                    String url = file.getName();
                    user.setPic(url);

                }
            }
            if (ValidationUtils.isBlank(user.getUserid()) || ValidationUtils.isBlank(user.getUsername())) {
                HttpSession session = request.getSession();
                session.setAttribute("addMsg", "员工编号和姓名不能为空！！！");
                session.setAttribute("user", user);
                response.sendRedirect(request.getContextPath() + "/user.do?method=toAddView");
                return;
            }

            if (login.getPsd() == null || login.getPsd().isEmpty()) {
                HttpSession session = request.getSession();
                session.setAttribute("addMsg", "密码不能为空！！！");
                session.setAttribute("user", user);
                response.sendRedirect(request.getContextPath() + "/user.do?method=toAddView");
                return;
            }

            //通过id查询员工
            User user1 = userService.selectOne(user.getUserid());

            //通过职位和部门查询员工
            User user2 = userService.selectPos(user.getPositionid(),user.getDepartmentid());

            //通过邮箱查询员工
            User user3 = userService.selectEmail(user.getEmail());

            //通过电话号码查询员工
            User user4 = userService.selectPhone(user.getPhone());
            if ("请选择性别".equals(user.getSex())) {
                HttpSession session = request.getSession();

                //传addMsg值
                session.setAttribute("addMsg", "请选择性别！！！");
                session.setAttribute("user", user);
                response.sendRedirect(request.getContextPath() + "/user.do?method=toAddView");
            }else if (user1!=null){

                HttpSession session = request.getSession();

                //传addMsg值
                session.setAttribute("addMsg","该员工编号已被使用！！!");
                session.setAttribute("user",user);
                response.sendRedirect(request.getContextPath()+"/user.do?method=toAddView");

            }else if(user1==null && user2!=null && "2".equals(user.getPositionid())){
                //职位冲突 之前经理加入待定
                userService.updateDepartment(user2.getUserid());

                //添加用户和账号密码头像
                login.setUserid(user.getUserid());
                login.setDel("0");
                userService.createUserWithLogin(user, login);

                //获取添加员工个人资料
                User user5 = userService.imgSelectById(user.getUserid());

                //把当前用户保存在 request 作用域中
                request.setAttribute("user", user5);

                //跳转到页面显示
                request.getRequestDispatcher("/profile.jsp").forward(request, response);

            }else if (user3!=null){
                HttpSession session = request.getSession();

                //传addMsg值
                session.setAttribute("addMsg","该邮箱已被注册！！!");
                session.setAttribute("user",user);
                response.sendRedirect(request.getContextPath()+"/user.do?method=toAddView");
            }else if(user4!=null) {
                HttpSession session = request.getSession();

                //传addMsg值
                session.setAttribute("addMsg","该号码已被使用！！!");
                session.setAttribute("user",user);
                response.sendRedirect(request.getContextPath()+"/user.do?method=toAddView");
            }else{

                    //添加用户和账号密码头像
                    login.setUserid(user.getUserid());
                    login.setDel("0");
                    userService.createUserWithLogin(user, login);

                    //把当前用户保存在 request 作用域中
                    request.setAttribute("user", user);

                    //获取添加员工个人资料
                    User user5 = userService.imgSelectById(user.getUserid());

                    //把当前用户保存在 request 作用域中
                    request.setAttribute("user", user5);

                    //跳转到页面显示
                    request.getRequestDispatcher("/profile.jsp").forward(request, response);

                }


        } catch (FileUploadException e) {
            log.error("操作异常", e);
        } catch (Exception e) {
            log.error("操作异常", e);
        }

    }

    //搜索员工
    protected void search(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        showUserPage(request, response, request.getParameter("sch"), request.getParameter("pageNo"), "search");
    }

    private void showUserPage(HttpServletRequest request, HttpServletResponse response,
                              String schParam, String pageNoParam, String method) throws ServletException, IOException {
        String sch = schParam == null ? "" : schParam.trim();
        int pageNo = parseInt(pageNoParam, 1);
        PageResult<User> page = userService.selectPage(sch, pageNo, 8);

        String baseUrl = request.getContextPath() + "/user.do?method=" + method;
        if (!sch.isEmpty()) {
            baseUrl += "&sch=" + URLEncoder.encode(sch, "UTF-8");
        }

        request.setAttribute("page", page);
        request.setAttribute("userList", page.getList());
        request.setAttribute("sch", sch);
        request.setAttribute("pageBaseUrl", baseUrl);
        request.getRequestDispatcher("/all-user.jsp").forward(request, response);
    }

    private int parseInt(String value, int defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    //删除员工
    protected void delOne(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String userid = request.getParameter("userid");

        if (ValidationUtils.isBlank(userid)) {
            response.sendRedirect(request.getContextPath() + "/user.do?method=userList");
            return;
        }
        userService.delUserCascade(userid);

        response.sendRedirect(request.getContextPath()+"/user.do?method=userList");

    }

    //查看个人资料
    protected void myView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //获取登录id
        HttpSession session = request.getSession();
        Login login = (Login) session.getAttribute("login");
        String loginUserid = login.getUserid();

        //通过id查询员工个人信息
        User user = userService.imgSelectById(loginUserid);


        //把当前用户保存在 request 作用域中
        request.setAttribute("user", user);


        //跳转到页面显示
        request.getRequestDispatcher("/profile.jsp").forward(request, response);

    }

    //查询联系人
    protected void contactsView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //获取登录id
        HttpSession session = request.getSession();
        Login login = (Login) session.getAttribute("login");
        String loginUserid = login.getUserid();


        //根据id查询信息
        User user = userService.userSelectById(loginUserid);

        if(user==null){

            user.setDepartmentid("0");
            user.setPositionid("0");

        }

        if (user.getPositionid().equals("1")){

            List<User> userList = userService.csSelectAll();

            //把当前用户保存在 request 作用域中
            request.setAttribute("userList", userList);
            request.setAttribute("loginUserid", loginUserid);

            //跳转到页面显示
            request.getRequestDispatcher("/contacts.jsp").forward(request, response);

        }else {

            //查询个人部门人员信息
            List<User> userList = userService.imgSelectAll(user.getDepartmentid());

            if (userList==null){

                request.setAttribute("mcg","暂无联系人");
            }

            //把当前用户保存在 request 作用域中
            request.setAttribute("userList", userList);
            request.setAttribute("loginUserid", loginUserid);

            //跳转到页面显示
            request.getRequestDispatcher("/contacts.jsp").forward(request, response);
        }



    }

    //查看联系人资料
    protected void toMyView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String userid = request.getParameter("userid");

        //通过id查询员工个人信息
        User user = userService.imgSelectById(userid);


        //把当前用户保存在 request 作用域中
        request.setAttribute("user", user);


        //跳转到页面显示
        request.getRequestDispatcher("/profile.jsp").forward(request, response);

    }

    //查询部门信息
    protected void toDepartmentView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //查询所有部门
        List<Department> departmentList = userService.selAllDepartment();

        //查询所有员工
        List<User> userList = userService.csSelectAll();

        //把当前用户保存在 request 作用域中
        request.setAttribute("userList", userList);
        request.setAttribute("departmentList", departmentList);

        //跳转到页面显示
        request.getRequestDispatcher("/teams_board.jsp").forward(request, response);

    }


}
