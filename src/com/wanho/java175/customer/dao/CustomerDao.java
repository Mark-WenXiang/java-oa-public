package com.wanho.java175.customer.dao;

import com.wanho.java175.customer.pojo.Customer;

import java.util.List;

public interface CustomerDao {
    List<Customer> selectAll();

    //获取客户数
    Customer selectCustomerCount();

    List<Customer> selectSearch(String sch);

    Customer selCusInformation(String customerid);

    Boolean cusDel(String customerid);

    Boolean cusRestore(String customerid);

    List<Customer> selectHidden();

    Boolean cusUpdate(Customer customer);

    Boolean cusNoteUpd(String customerid,String customernote);

    //查询当前最大客户编号（新增时用于生成主键）
    int selectMaxCustomerId();

    //新增客户
    Boolean cusAdd(Customer customer);
}
