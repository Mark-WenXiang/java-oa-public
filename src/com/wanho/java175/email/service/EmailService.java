package com.wanho.java175.email.service;

import com.wanho.java175.email.pojo.Email;
import com.wanho.java175.user.pojo.User;

import java.util.List;

public interface EmailService {
    List<Email> selectEmailById(String userid);

    Email selectEmailNoRead(String userid);

    List<Email> selectSearch(String sch, String userid);

    List<User> selectGetEmail(String getemail);

    boolean sendEmail(Email email);

    Email selectMyEmail(String userid);

    List<Email> selectDelEmailById(String userid);

    Email selectEmailDel(String userid);

    boolean updateStates(long emailid);

    boolean delF(long emailid);
}
