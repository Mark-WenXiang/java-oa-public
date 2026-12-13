package com.wanho.java175.login.service.impl;

import com.wanho.java175.login.dao.LoginDao;
import com.wanho.java175.login.dao.impl.LoginDaoImpl;
import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.login.service.LoginService;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.util.PasswordUtil;

import java.util.List;

public class LoginServiceImpl implements LoginService {
    private LoginDao loginDao = new LoginDaoImpl();

    @Override
    public Login selectByUserId(String userid, String psd) {
        Login login = loginDao.selectByUserId(userid);
        if (login == null || !PasswordUtil.check(psd, login.getPsd())) {
        return null;
        }
        return login;
}

    @Override
    public User selectByUserPhone(String phone) {
        User user = loginDao.selectByUserPhone(phone);
        if (user == null || user.getPhone() == null || !user.getPhone().equals(phone) || user.getUserid() == null) {
            return null;
        }
        return user;
    }


    @Override
    public boolean update(Login login) {
        return loginDao.update(login);
    }

    @Override
    public User selectPidByNow(String userid) {
        return loginDao.selectPidByNow(userid);
    }


}
