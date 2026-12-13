package com.wanho.java175.email.service.impl;

import com.wanho.java175.email.dao.EmailDao;
import com.wanho.java175.email.dao.impl.EmailDaoImpl;
import com.wanho.java175.email.pojo.Email;
import com.wanho.java175.email.service.EmailService;
import com.wanho.java175.user.pojo.User;

import java.util.List;

public class EmailServiceImpl implements EmailService {
    private EmailDao emailDao = new EmailDaoImpl();

    @Override
    public List<Email> selectEmailById(String userid) {
        return emailDao.selectEmailById(userid);
    }

    @Override
    public Email selectEmailNoRead(String userid) {
        return emailDao.selectEmailNoRead(userid);
    }

    @Override
    public List<Email> selectSearch(String sch, String userid) {
        return emailDao.selectSearch(sch,userid);
    }

    @Override
    public List<User> selectGetEmail(String getemail) {
        return emailDao.selectGetEmail(getemail);
    }

    @Override
    public boolean sendEmail(Email email) {
        return emailDao.sendEmail(email);
    }

    @Override
    public Email selectMyEmail(String userid) {
        return emailDao.selectMyEmail(userid);
    }

    @Override
    public List<Email> selectDelEmailById(String userid) {
        return emailDao.selectDelEmailById(userid);
    }

    @Override
    public Email selectEmailDel(String userid) {
        return emailDao.selectEmailDel(userid);
    }

    @Override
    public boolean updateStates(long emailid) {
        return emailDao.updateStates(emailid);
    }

    @Override
    public boolean delF(long emailid) {
        return emailDao.delF(emailid);
    }
}
