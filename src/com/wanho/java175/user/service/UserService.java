package com.wanho.java175.user.service;

import com.wanho.java175.department.pojo.Department;
import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.util.PageResult;
import com.wanho.java175.wages.pojo.Wages;

import java.util.List;

public interface UserService {
    List<User> selectAll();

    User selectOne(String userid);

    boolean bossUpdate(User user);

    boolean insert(User user);


    List<User> selectSearch(String sch);

    PageResult<User> selectPage(String sch, int pageNo, int pageSize);

    boolean delOne(String userid);

    boolean myUpdate(User user);

    User userSelectById(String userid);

    boolean delOneLogin(String userid);

    List<Department> selAllDepartment();

    boolean updateLogin(Login login);

    boolean insertOneLogin(Login login);

    void createUserWithLogin(User user, Login login);

    void delUserCascade(String userid);

    User selectImg(String loginUserid);

    boolean insertImg(User user);

    User selectPos(String positionid, String departmentid);

    User selectEmail(String email);

    boolean updateDepartment(String userid);

    User selectPhone(String phone);

    User imgSelectById(String loginUserid);

    boolean updateImg(User user);

    boolean addWages(User user);

    boolean delImg(String userid);

    boolean delWages(String userid);

    Wages selWages(String userid);

    boolean updateWages(User user);

    boolean delWagesDetail(String userid);

    List<User> imgSelectAll(String departmentid);

    List<User> csSelectAll();
}
