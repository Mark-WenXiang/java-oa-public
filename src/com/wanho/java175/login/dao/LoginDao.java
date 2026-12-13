package com.wanho.java175.login.dao;

import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.user.pojo.User;

import java.util.List;

public interface LoginDao {
    Login selectByUserId(String userid);
    User selectByUserPhone(String phone);
    boolean update(Login login);

    User selectPidByNow(String userid);
}
