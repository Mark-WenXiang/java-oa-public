package com.wanho.java175.customer.dao.impl;

import com.wanho.java175.customer.dao.CustomerDao;
import com.wanho.java175.customer.pojo.Customer;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;
import com.wanho.java175.util.PageResult;

import java.util.List;

public class CustomerDaoImpl implements CustomerDao {

    private JDBCTemplate jdbcTemplate = new JDBCTemplate();

    //查询所有客户
    @Override
    public List<Customer> selectAll() {
        String sql = "select customerid, customercompany, customername,customerphone,customeremail,customercity,customerintroduct,customerface\n" +
                "from customer where customerdel = 0";
        Object[] paramAy = {};
        return jdbcTemplate.queryList(sql, rs -> MapperUtil.mapper(rs, Customer.class), paramAy);
    }

    //查询客户数量
    public Customer selectCustomerCount() {
        String sql = "select count(0) customercount from customer where customerdel = 0";
        Object[] paramAy = {};
        return (Customer) jdbcTemplate.queryObject(sql, rs -> MapperUtil.mapper(rs, Customer.class), paramAy);
    }

    //搜索客户信息
    @Override
    public List<Customer> selectSearch(String sch) {
        String sql = "select customerid, customercompany, customername,customerphone,customeremail,customerintroduct,customercity,customerface from customer where (customercompany like  ? or customername like ? or customerphone like ? or customeremail like ? or customercity like ?) and customerdel = 0";

        String pattern = "%" + sch + "%";
        Object[] paramAy = {pattern, pattern, pattern, pattern, pattern} ;

        return jdbcTemplate.queryList(sql,rs-> MapperUtil.mapper(rs, Customer.class),paramAy);
    }

    @Override
    public PageResult<Customer> selectPage(String sch, int pageNo, int pageSize) {
        String selectSql = "select customerid, customercompany, customername,customerphone,customeremail,"
                + "customercity,customerintroduct,customerface from customer where customerdel = 0";
        String countSql = "select count(*) from customer where customerdel = 0";
        Object[] params = new Object[0];
        if (sch != null && !sch.trim().isEmpty()) {
            String pattern = "%" + sch.trim() + "%";
            String filter = " and (customercompany like ? or customername like ? or customerphone like ? "
                    + "or customeremail like ? or customercity like ?)";
            selectSql += filter;
            countSql += filter;
            params = new Object[]{pattern, pattern, pattern, pattern, pattern};
        }
        return jdbcTemplate.queryPage(selectSql + " order by customerid", countSql,
                rs -> MapperUtil.mapper(rs, Customer.class), pageNo, pageSize, params);
    }

    //查看选定客户详情
    @Override
    public Customer selCusInformation(String customerid) {
        String sql = "select customerid, customercompany, customername,customerphone,customeremail,customerintroduct,customercity,customerface,customernote from customer where customerid = ?";
        Object[] paramAy = {customerid} ;
        return (Customer) jdbcTemplate.queryObject(sql, rs-> MapperUtil.mapper(rs, Customer.class),paramAy);
    }

    //隐藏选定的客户
    @Override
    public Boolean cusDel(String customerid) {
        String sql = "update customer set customerdel=1 where customerid=?" ;
        Object[] paramAy = {customerid} ;
        return jdbcTemplate.update(sql,paramAy) ;
    }

    //恢复选定客户
    @Override
    public Boolean cusRestore(String customerid) {
        String sql = "update customer set customerdel=0 where customerid=?" ;
        Object[] paramAy = {customerid} ;
        return jdbcTemplate.update(sql,paramAy) ;
    }

    //查看被隐藏的客户
    @Override
    public List<Customer> selectHidden() {
        String sql = "select customerid, customercompany, customername,customerphone,customeremail,customercity,customerintroduct,customerface\n" +
                "from customer where customerdel = 1";
        Object[] paramAy = {};
        return jdbcTemplate.queryList(sql, rs -> MapperUtil.mapper(rs, Customer.class), paramAy);
    }

    //修改客户信息
    @Override
    public Boolean cusUpdate(Customer customer) {
        String sql = "update  customer set customername=?,customerphone=?,customeremail=?,customercity=? where customerid=?";
        Object[] paramAy = {customer.getCustomername(),customer.getCustomerphone(),customer.getCustomeremail(),customer.getCustomercity(),customer.getCustomerid()};
        return jdbcTemplate.update(sql, paramAy);
    }

    @Override
    public Boolean cusNoteUpd(String customerid,String customernote) {
        String sql = "update  customer set customernote=? where customerid=?";
        Object[] paramAy = {customernote,customerid};
        return jdbcTemplate.update(sql, paramAy);
    }

    //查询当前最大客户编号
    @Override
    public int selectMaxCustomerId() {
        String sql = "select ifnull(max(customerid),0) from customer";
        return jdbcTemplate.queryInt(sql);
    }

    //新增客户
    @Override
    public Boolean cusAdd(Customer customer) {
        String sql = "insert into customer (customerid,customercompany,customername,customerphone,customeremail,customercity,customerintroduct,customerface,customernote,customerdel) values (?,?,?,?,?,?,?,?,?,'0')";
        Object[] paramAy = {customer.getCustomerid(),customer.getCustomercompany(),customer.getCustomername(),customer.getCustomerphone(),customer.getCustomeremail(),customer.getCustomercity(),customer.getCustomerintroduct(),customer.getCustomerface(),customer.getCustomernote()};
        return jdbcTemplate.update(sql, paramAy);
    }

}
