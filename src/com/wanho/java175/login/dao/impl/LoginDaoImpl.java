package com.wanho.java175.login.dao.impl;

import com.wanho.java175.login.dao.LoginDao;
import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;

import java.util.List;

public class LoginDaoImpl implements LoginDao {
    private JDBCTemplate jdbcTemplate = new JDBCTemplate();

    @Override
    public Login selectByUserId(String userid) {
        String sql = "select userid,psd from login where userid = ? and del = '0' ";
        Object[] paramAy = {userid} ;
        return (Login)jdbcTemplate.queryObject(sql,rs -> MapperUtil.mapper(rs,Login.class),paramAy);
    }

    @Override
    public User selectByUserPhone(String phone) {
        String sql = "select userid,username,departmentid,positionid,sex,email,phone,introduce,del from user where phone = ? and del = '0' ";
        Object[] paramAy = {phone} ;
        return (User) jdbcTemplate.queryObject(sql,rs -> MapperUtil.mapper(rs,User.class),paramAy);
    }

    @Override
    public boolean update(Login login) {
        String sql = "update login set psd = ? where userid = ? ";
        Object[] paramAy = {login.getPsd(),login.getUserid()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    @Override
    public User selectPidByNow(String userid) {
        String sql = "select userid,username,departmentid,positionid,sex,email,phone,introduce,del from user where userid = ? ";
        Object[] paramAy = {userid} ;
        return (User) jdbcTemplate.queryObject(sql,rs -> MapperUtil.mapper(rs,User.class),paramAy);
    }
}
