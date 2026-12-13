package com.wanho.java175.user.service.impl;

import com.wanho.java175.department.pojo.Department;
import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.user.dao.UserDao;
import com.wanho.java175.user.dao.impl.UserDaoImpl;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.user.service.UserService;
import com.wanho.java175.util.AppException;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.PageResult;
import com.wanho.java175.util.RequestUtil;
import com.wanho.java175.wages.pojo.Wages;


import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.List;


public class UserServiceImpl implements UserService {

    private UserDao userDao = (UserDao) new UserDaoImpl();
    private JDBCTemplate jdbcTemplate = new JDBCTemplate();

    @Override
    public List<User> selectAll() {
        return userDao.selectAll();
    }

    @Override
    public User selectOne(String userid) {
        return userDao.selectOne(userid);
    }

    @Override
    public boolean bossUpdate(User user) {
        return userDao.bossUpdate(user);
    }

    @Override
    public boolean insert(User user) {
        Date time= new java.sql.Date(new java.util.Date().getTime());
        user.setCreatetime(time);
        return userDao.insert(user);
    }

    @Override
    public List<User> selectSearch(String sch) {
        List<User> userList =  userDao.selectSearch(sch);
        return userList ;
    }

    @Override
    public PageResult<User> selectPage(String sch, int pageNo, int pageSize) {
        return userDao.selectPage(sch, pageNo, pageSize);
    }

    @Override
    public boolean delOne(String userid) {
        return userDao.delOne(userid);
    }

    @Override
    public boolean myUpdate(User user) {
        return userDao.myUpdate(user);
    }

    @Override
    public User userSelectById(String userid) {
        return userDao.userSelectById(userid);
    }

    @Override
    public boolean delOneLogin(String userid) {
        return userDao.delOneLogin(userid);
    }

    @Override
    public List<Department> selAllDepartment() {
        return userDao.selAllDepartment();
    }

    @Override
    public boolean updateLogin(Login login) {
        return userDao.updateLogin(login);
    }

    @Override
    public boolean insertOneLogin(Login login) {
        return userDao.insertOneLogin(login);
    }

    @Override
    public void createUserWithLogin(User user, Login login) {
        jdbcTemplate.executeInTransaction(() -> {
            Date time = new java.sql.Date(new java.util.Date().getTime());
            user.setCreatetime(time);
            if (!userDao.insert(user)) {
                throw new AppException(500, "创建员工失败");
            }
            if (!userDao.insertOneLogin(login)) {
                throw new AppException(500, "创建登录账号失败");
            }
            if (!userDao.insertImg(user)) {
                throw new AppException(500, "创建员工头像记录失败");
            }
            if (!userDao.addWages(user)) {
                throw new AppException(500, "创建员工工资记录失败");
            }
            return null;
        });
    }

    @Override
    public void delUserCascade(String userid) {
        jdbcTemplate.executeInTransaction(() -> {
            userDao.delOneLogin(userid);
            userDao.delOne(userid);
            userDao.delImg(userid);
            userDao.delWages(userid);
            userDao.delWagesDetail(userid);
            return null;
        });
    }

    @Override
    public User selectImg(String loginUserid) {
        return userDao.selectImg(loginUserid);
    }

    @Override
    public boolean insertImg(User user) {
        return userDao.insertImg(user);
    }

    @Override
    public User selectPos(String positionid, String departmentid) {
        return userDao.selectPos(positionid, departmentid);
    }

    @Override
    public User selectEmail(String email) {
        return userDao.selectEmail(email);
    }

    @Override
    public boolean updateDepartment(String userid) {
        return userDao.updateDepartment(userid);
    }

    @Override
    public User selectPhone(String phone) {
        return userDao.selectPhone(phone);
    }

    @Override
    public User imgSelectById(String loginUserid) {
        return userDao.imgSelectById(loginUserid);
    }

    @Override
    public boolean updateImg(User user) {
        return userDao.updateImg(user);
    }

    @Override
    public boolean addWages(User user) {
        return userDao.addWages(user);
    }

    @Override
    public boolean delImg(String userid) {
        return userDao.delImg(userid);
    }

    @Override
    public boolean delWages(String userid) {
        return userDao.delWages(userid);
    }

    @Override
    public Wages selWages(String userid) {
        return userDao.selWages(userid);
    }

    @Override
    public boolean updateWages(User user) {
        return userDao.updateWages(user);
    }

    @Override
    public boolean delWagesDetail(String userid) {
        return userDao.delWagesDetail( userid);
    }

    @Override
    public List<User> imgSelectAll(String departmentid) {
        return userDao.imgSelectAll(departmentid);
    }

    @Override
    public List<User> csSelectAll() {
        return userDao.csSelectAll();
    }
}
