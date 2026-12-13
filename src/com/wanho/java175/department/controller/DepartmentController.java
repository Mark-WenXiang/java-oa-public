package com.wanho.java175.department.controller;


import lombok.extern.slf4j.Slf4j;
import com.wanho.java175.department.service.DepartmentService;
import com.wanho.java175.department.service.impl.DepartmentServiceImpl;
import com.wanho.java175.department.pojo.Department;
import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.util.PageResult;
import com.wanho.java175.util.RequestUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

@WebServlet("/dep.do")
@Slf4j
public class DepartmentController extends HttpServlet {

    private DepartmentService departmentService = (DepartmentService) new DepartmentServiceImpl();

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

    protected void depList(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        showDepartmentPage(request, response, request.getParameter("sch"), request.getParameter("pageNo"), "depList");
    }

    protected void updateView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //通过部门编号查询部门信息
        String departmentid = request.getParameter("departmentid");

        Department department = departmentService.selectOne(departmentid);

        List<Department> userNameList =  departmentService.selectUsernameList(departmentid);

        //获取部门经理提交给修改员工界面
        request.setAttribute("userNameList",userNameList);

        //获取原本部门经理id
        String nowManagerId = request.getParameter("nowManagerId");
        request.setAttribute("nowManagerId",nowManagerId);

        //获取部门对象数据提交给修改员工界面
        request.setAttribute("department",department);

        request.getRequestDispatcher("/update-department.jsp").forward(request,response);

    }

    protected void informationDep(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //通过部门编号查询部门信息
        String departmentid = request.getParameter("departmentid");

        Department department = departmentService.selectInformation(departmentid);

        //将获取到的数据提交给information-department界面
        request.setAttribute("department",department);

        request.getRequestDispatcher("/information-department.jsp").forward(request,response);

    }

    //搜索框方法
    protected  void searchDep(HttpServletRequest request,HttpServletResponse response) throws ServletException, IOException {
        showDepartmentPage(request, response, request.getParameter("sch"), request.getParameter("pageNo"), "searchDep");
    }

    private void showDepartmentPage(HttpServletRequest request, HttpServletResponse response,
                                    String schParam, String pageNoParam, String method) throws ServletException, IOException {
        String sch = schParam == null ? "" : schParam.trim();
        int pageNo = parseInt(pageNoParam, 1);
        PageResult<Department> page = departmentService.selectPage(sch, pageNo, 8);

        String baseUrl = request.getContextPath() + "/dep.do?method=" + method;
        if (!sch.isEmpty()) {
            baseUrl += "&sch=" + URLEncoder.encode(sch, "UTF-8");
        }

        request.setAttribute("page", page);
        request.setAttribute("depList", page.getList());
        request.setAttribute("sch", sch);
        request.setAttribute("pageBaseUrl", baseUrl);
        request.getRequestDispatcher("/department.jsp").forward(request, response);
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

    //添加部门界面
    protected void toAddView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        List<Department> managerList = departmentService.selAddUserList();

        //将获取到的 暂无部门经理id 数据发送给 添加部门 JSP
        request.setAttribute("managerList",managerList);

        request.getRequestDispatcher("./add-department.jsp").forward(request,response);
    }

    //添加部门
    protected void addDep(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Department department = RequestUtil.parseRequest(request, Department.class);

        //创建时间、更新时间均设为当前时间（manager 字段非 Department 属性，BeanUtils 自动忽略）
        java.sql.Date now = new java.sql.Date(System.currentTimeMillis());
        department.setCreatetime(now);
        department.setUpdatetime(now);

        departmentService.insert(department);

        response.sendRedirect(request.getContextPath()+"/dep.do?method=depList");
    }


    //修改部门
    protected void update(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Department department = RequestUtil.parseRequest(request, Department.class);

        //获取原本部门经理id
        String nowManagerId = request.getParameter("nowManagerId");
        request.setAttribute("nowManagerId",nowManagerId);


        departmentService.update(department);

//        departmentService.updateUserDepId(nowManagerId);

        response.sendRedirect(request.getContextPath()+"/dep.do?method=depList");

    }

    //删除部门
    protected void deleteDep(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Department department = RequestUtil.parseRequest(request, Department.class);

        departmentService.delete(department);

        response.sendRedirect(request.getContextPath()+"/dep.do?method=depList");

    }

    protected void myinformationDep(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //获取登录id
        HttpSession session = request.getSession();
        Login login = (Login) session.getAttribute("login");
        String loginUserid = login.getUserid();

        //查询本人属于什么部门
        Department department = departmentService.selectMyDepartment(loginUserid);

        //将获取到的数据提交给information-department界面
        request.setAttribute("department",department);

        request.getRequestDispatcher("/information-department.jsp").forward(request,response);

    }

}
