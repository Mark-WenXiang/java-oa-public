package com.wanho.java175.customer.services.impl;

import com.wanho.java175.customer.dao.CustomerDao;
import com.wanho.java175.customer.dao.impl.CustomerDaoImpl;
import com.wanho.java175.customer.pojo.Customer;
import com.wanho.java175.customer.services.CustomerService;
import com.wanho.java175.util.PageResult;

import java.util.List;

public class CustomerServiceImpl implements CustomerService {

    private CustomerDao customerDao = new CustomerDaoImpl();

    @Override
    public List<Customer> selectAll() {

        return customerDao.selectAll();
    }

    @Override
    public Customer selectCustomerCount() {
        return customerDao.selectCustomerCount();
    }

    @Override
    public List<Customer> selectSearch(String sch) {

        List<Customer> customerList = customerDao.selectSearch(sch);
        return customerList;
    }

    @Override
    public PageResult<Customer> selectPage(String sch, int pageNo, int pageSize) {
        return customerDao.selectPage(sch, pageNo, pageSize);
    }

    @Override
    public Customer selCusInformation(String customerid) {

        /**
         * 初始化客户界面 未获取到单个客户 则返回固定头像
         */
        if (customerid.equals("0")) {
            Customer customer = new Customer();
            customer.setCustomercompany("点击查看详情...");
            customer.setCustomerface("0(0).jpg");
            customer.setCustomernote("暂无备注信息");
            return customer;
        }else{

        return customerDao.selCusInformation(customerid);
        }
    }

    @Override
    public Boolean cusDel(String customerid) {
        return customerDao.cusDel(customerid);
    }

    @Override
    public Boolean cusRestore(String customerid) {
        return customerDao.cusRestore(customerid);
    }

    @Override
    public List<Customer> selectHidden() {
        return customerDao.selectHidden();
    }

    @Override
    public Boolean cusUpdate(Customer customer) {
        return customerDao.cusUpdate(customer);
    }

    @Override
    public Boolean cusNoteUpd(String customerid,String customernote) {
        return customerDao.cusNoteUpd(customerid,customernote);
    }

    @Override
    public Boolean cusAdd(Customer customer) {
        //客户编号用 max+1 生成（customer.customerid 非自增，对已有库零侵入）
        customer.setCustomerid(customerDao.selectMaxCustomerId() + 1);
        if (customer.getCustomerface() == null || customer.getCustomerface().isEmpty()) {
            customer.setCustomerface("0(0).jpg");//默认头像
        }
        return customerDao.cusAdd(customer);
    }


}
