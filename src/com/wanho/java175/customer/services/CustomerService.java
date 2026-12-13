package com.wanho.java175.customer.services;

import com.wanho.java175.customer.pojo.Customer;
import com.wanho.java175.util.PageResult;

import java.util.List;

public interface CustomerService {

    List<Customer> selectAll();

    Customer selectCustomerCount();

    List<Customer> selectSearch(String sch);

    PageResult<Customer> selectPage(String sch, int pageNo, int pageSize);

    Customer selCusInformation(String customerid);

    Boolean cusDel(String customerid);

    Boolean cusRestore(String customerid);

    List<Customer> selectHidden();

    Boolean cusUpdate(Customer customer);

    Boolean cusNoteUpd(String customerid,String customernote);

    //新增客户（Service 内生成主键）
    Boolean cusAdd(Customer customer);
}
