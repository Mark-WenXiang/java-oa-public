package com.wanho.java175.login.service;

import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.user.pojo.User;

import java.util.List;

public interface LoginService {
    Login selectByUserId(String userid,String psd);
    User selectByUserPhone(String phone);
    boolean update(Login login);

    User selectPidByNow(String userid);
}
