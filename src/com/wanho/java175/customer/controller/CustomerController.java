package com.wanho.java175.customer.controller;

import lombok.extern.slf4j.Slf4j;
import com.wanho.java175.customer.pojo.Customer;
import com.wanho.java175.customer.services.CustomerService;
import com.wanho.java175.customer.services.impl.CustomerServiceImpl;
import com.wanho.java175.util.PageResult;
import com.wanho.java175.util.RequestUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

@WebServlet("/customer.do")
@Slf4j
public class CustomerController extends HttpServlet {
    private CustomerService customerService = new CustomerServiceImpl();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        this.doGet(request, response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            request.setCharacterEncoding("UTF-8");
            String method = request.getParameter("method");
            Method m = this.getClass().getDeclaredMethod(method, HttpServletRequest.class, HttpServletResponse.class);
            m.invoke(this, request, response);
        } catch (NoSuchMethodException e) {
            log.error("操作异常", e);
            response.sendError(404, "请求的方法不存在");
        } catch (IllegalAccessException e) {
            log.error("操作异常", e);
            response.sendError(504, "方法访问受限");
        } catch (InvocationTargetException e) {
            log.error("操作异常", e);
            response.sendError(505, "方法执行异常，请稍后重试");
        }
    }

    //查询所有客户
    protected void customerView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        showCustomerPage(request, response, "", request.getParameter("pageNo"), "customerView");
    }

    //搜索客户
    protected void schCustomer(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        showCustomerPage(request, response, request.getParameter("sch"), request.getParameter("pageNo"), "schCustomer");
    }

    private void showCustomerPage(HttpServletRequest request, HttpServletResponse response,
                                  String schParam, String pageNoParam, String method) throws ServletException, IOException {
        String sch = schParam == null ? "" : schParam.trim();
        int pageNo = parseInt(pageNoParam, 1);
        PageResult<Customer> page = customerService.selectPage(sch, pageNo, 8);

        String baseUrl = request.getContextPath() + "/customer.do?method=" + method;
        if (!sch.isEmpty()) {
            baseUrl += "&sch=" + URLEncoder.encode(sch, "UTF-8");
        }

        request.setAttribute("page", page);
        request.setAttribute("customerList", page.getList());
        request.setAttribute("sch", sch);
        request.setAttribute("pageBaseUrl", baseUrl);

        //查询客户数量
        Customer customercount = customerService.selectCustomerCount();
        request.setAttribute("customercount", customercount);

        //获取被隐藏的客户
        List<Customer> cusHiddenList = customerService.selectHidden();
        request.setAttribute("cusHiddenList", cusHiddenList);//提交被隐藏的客户List

        //传递一个空对象 用于初始化客户信息
        Customer customerInf = customerService.selCusInformation("0");
        request.setAttribute("customerInf", customerInf);

        request.getRequestDispatcher("/customer.jsp").forward(request, response);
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

    //查询客户详情
    protected void cusInformation(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //获取所有客户
        List<Customer> customerList = customerService.selectAll();

        //获取客户Id
        String customerid = request.getParameter("customerid");

        //查看选定客户详情
        Customer customerInf = customerService.selCusInformation(customerid);

        //查看客户数
        Customer customercount = customerService.selectCustomerCount();

        //获取被隐藏的客户
        List<Customer> cusHiddenList = customerService.selectHidden();


        request.setAttribute("cusHiddenList", cusHiddenList);//提交被隐藏的客户List

        request.setAttribute("customerList", customerList);//提交全体客户

        request.setAttribute("customerInf", customerInf);//提交选定客户对象

        request.setAttribute("customercount", customercount);//提交客户数量

        request.getRequestDispatcher("/customer.jsp").forward(request, response);
    }

    //隐藏客户记录
    protected void cusDel(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //获取客户Id
        String customerid = request.getParameter("customerid");

        //删除选定客户详情
        customerService.cusDel(customerid);

        //获取所有客户
        List<Customer> customerList = customerService.selectAll();

        //查看客户数
        Customer customercount = customerService.selectCustomerCount();

        //获取被隐藏的客户
        List<Customer> cusHiddenList = customerService.selectHidden();

        //传递一个空对象 用于初始化客户信息
        Customer customerInf = customerService.selCusInformation("0");


        request.setAttribute("customerInf", customerInf);//提交空头像

        request.setAttribute("customerList", customerList);//提交全体客户

        request.setAttribute("cusHiddenList", cusHiddenList);//提交被隐藏的客户List

        request.setAttribute("customercount", customercount);//提交客户数量

        request.getRequestDispatcher("/customer.jsp").forward(request, response);
    }

    //恢复客户记录
    protected void cusRestore(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //获取客户Id
        String customerid = request.getParameter("customerid");
        customerService.cusRestore(customerid);//恢复选定客户详情

        //获取被隐藏的客户
        List<Customer> cusHiddenList = customerService.selectHidden();

        //查看客户数
        Customer customercount = customerService.selectCustomerCount();

        //获取所有客户
        List<Customer> customerList = customerService.selectAll();

        //传递一个空对象 用于初始化客户信息
        Customer customerInf = customerService.selCusInformation("0");


        request.setAttribute("customerList", customerList);//提交未被隐藏的客户List

        request.setAttribute("customerInf", customerInf);//提交空客户头像

        request.setAttribute("cusHiddenList", cusHiddenList);//提交被隐藏的客户List

        request.setAttribute("customercount", customercount);//提交客户数量

        request.getRequestDispatcher("/customer.jsp").forward(request, response);
    }


    //回显修改客户信息界面
    protected void cusUpdView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //获取需要修改的客户Id
        String customerid = request.getParameter("customerid");
        //查看需要修改的客户详情
        Customer customerUpd = customerService.selCusInformation(customerid);

        request.setAttribute("customerUpd", customerUpd);//回显需要修改的客户信息


        request.getRequestDispatcher("/update-customer.jsp").forward(request, response);
    }

    //修改客户 备注界面 并回显客户信息
    protected void cusNote(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //获取前端被选定的对象
//        Customer customer = RequestUtil.parseRequest(request, Customer.class);

        String customerid = request.getParameter("customerid");
        String customernote = request.getParameter("customernote");
        System.out.println("note"+customernote);
        System.out.println(customerid);

        customerService.cusNoteUpd(customerid,customernote);//修改客户备注

        //获取 被修改客户的Id  备注信息
//        String customerid = request.getParameter("customerid");
        Customer customerInf = customerService.selCusInformation(customerid);

        //获取所有客户
        List<Customer> customerList = customerService.selectAll();

        //查看客户数
        Customer customercount = customerService.selectCustomerCount();

        //获取被隐藏的客户
        List<Customer> cusHiddenList = customerService.selectHidden();


        request.setAttribute("cusHiddenList", cusHiddenList);//提交被隐藏的客户List

        request.setAttribute("customerList", customerList);//提交全体客户

        request.setAttribute("customerInf", customerInf);//提交被修改客户备注信息的对象

        request.setAttribute("customercount", customercount);//提交客户数量

        request.getRequestDispatcher("/customer.jsp").forward(request, response);
    }

    //更新客户信息
    protected void cusUpd(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Customer customer = RequestUtil.parseRequest(request, Customer.class);

        //修改客户信息
        customerService.cusUpdate(customer);

        //传递一个空对象 用于初始化客户信息
        Customer customerInf = customerService.selCusInformation("0");
        request.setAttribute("customerInf", customerInf);

        //获取被隐藏的客户
        List<Customer> cusHiddenList = customerService.selectHidden();
        request.setAttribute("cusHiddenList", cusHiddenList);//提交被隐藏的客户List

        //获取所有客户
        List<Customer> customerList = customerService.selectAll();
        request.setAttribute("customerList", customerList);

        request.getRequestDispatcher("/customer.jsp").forward(request, response);
    }

    //回显新增客户界面
    protected void toAddCusView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/add-customer.jsp").forward(request, response);
    }

    //新增客户
    protected void addCus(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Customer customer = RequestUtil.parseRequest(request, Customer.class);
        customerService.cusAdd(customer);
        //新增后重定向回客户列表（PRG，避免刷新重复提交）
        response.sendRedirect(request.getContextPath()+"/customer.do?method=customerView");
    }

}