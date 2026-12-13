package com.wanho.java175.user.dao.impl;


import com.wanho.java175.department.pojo.Department;
import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.user.dao.UserDao;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;
import com.wanho.java175.util.PageResult;
import com.wanho.java175.wages.pojo.Wages;

import java.util.List;


public class UserDaoImpl implements UserDao {
private JDBCTemplate jdbcTemplate = new JDBCTemplate();

    //查询所有员工
    @Override
    public List<User> selectAll() {
        String sql = "select u.userid,u.username,u.sex,d.name departmentname,p.name positionname\n" +
                "from user u,department d,position p where \n" +
                "                                     u.del=0 and  u.departmentid=d.departmentid and u.positionid = p.positionid" ;
        Object[] paramAy = {} ;
        return jdbcTemplate.queryList(sql,rs-> MapperUtil.mapper(rs, User.class),paramAy);
    }

    //查询个人
    @Override
    public User selectOne(String userid) {
        String sql = "select userid,username,positionid,departmentid,sex,email,phone,createtime,introduce,del  from user where userid = ? ";
        Object[] paramAy = {userid} ;
        return (User) jdbcTemplate.queryObject(sql,rs-> MapperUtil.mapper(rs, User.class),paramAy);
    }

    //添加员工
    @Override
    public boolean insert(User user) {
        String sql = "insert into user (userid,username,departmentid,positionid,sex,email,phone,createtime,introduce,del) values(?,?,?,?,?,?,?,?,?,0)";
        Object[] paramAy = {user.getUserid(),user.getUsername(),user.getDepartmentid(),user.getPositionid(),user.getSex(),user.getEmail(),user.getPhone(),user.getCreatetime(),user.getIntroduce()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    //搜索员工
    @Override
    public List<User> selectSearch(String sch) {
        String sql = "select u.userid,u.username,u.sex,d.name departmentname,p.name positionname,u.email,u.phone,u.introduce from user u,department d,position p where\n" +
                "     (u.departmentid=d.departmentid and u.positionid = p.positionid and u.del = 0) and \n"+
                "    (u.userid like  ?\n" +
                "    or u.username like  ? or d.name like  ? or p.name like ? or sex like ?  )";

        String pattern = "%" + sch + "%";
        Object[] paramAy = {pattern, pattern, pattern, pattern, pattern} ;

        return jdbcTemplate.queryList(sql,rs-> MapperUtil.mapper(rs, User.class),paramAy);
    }

    @Override
    public PageResult<User> selectPage(String sch, int pageNo, int pageSize) {
        String selectSql = "select u.userid,u.username,u.sex,u.email,u.phone,u.introduce,"
                + "d.name departmentname,p.name positionname "
                + "from user u,department d,position p where u.del=0 "
                + "and u.departmentid=d.departmentid and u.positionid=p.positionid";
        String countSql = "select count(*) from user u,department d,position p where u.del=0 "
                + "and u.departmentid=d.departmentid and u.positionid=p.positionid";
        Object[] params = new Object[0];
        if (sch != null && !sch.trim().isEmpty()) {
            String pattern = "%" + sch.trim() + "%";
            String filter = " and (u.userid like ? or u.username like ? or d.name like ? or p.name like ? or u.sex like ?)";
            selectSql += filter;
            countSql += filter;
            params = new Object[]{pattern, pattern, pattern, pattern, pattern};
        }
        return jdbcTemplate.queryPage(selectSql + " order by u.userid", countSql,
                rs -> MapperUtil.mapper(rs, User.class), pageNo, pageSize, params);
    }

    //删除员工
    @Override
    public boolean delOne(String userid) {
        String sql = "update user  set del=1 where userid=? " ;
        Object[] paramAy = {userid} ;
        return jdbcTemplate.update(sql,paramAy) ;
    }

    //修改职位
    @Override
    public boolean bossUpdate(User user) {
        String sql = "update  user set positionid=?,departmentid=? where userid=?";
        Object[] paramAy = {user.getPositionid(),user.getDepartmentid(),user.getUserid()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    //修改个人资料
    @Override
    public boolean myUpdate(User user) {
        String sql = "update  user set username=?,sex=?,email=?,phone=?,introduce=? where userid=?";
        Object[] paramAy = {user.getUsername(),user.getSex(),user.getEmail(),user.getPhone(),user.getIntroduce(),user.getUserid()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    //查看员工
    @Override
    public User userSelectById(String userid) {
        String sql = "select u.userid,u.username,u.sex,u.email,u.introduce,u.departmentid,u.positionid,d.name departmentname,p.name positionname,u.email,u.phone,u.introduce\n" +
                "  from user u,department d,position p where  u.userid = ?\n" +
                "  and u.departmentid=d.departmentid and u.positionid = p.positionid and u.del = 0";

        Object[] paramAy = {userid} ;

        return (User)jdbcTemplate.queryObject(sql,rs-> MapperUtil.mapper(rs, User.class),paramAy);
    }

    //删除账号
    @Override
    public boolean delOneLogin(String userid) {
        String sql = "update login  set del=1 where userid=? " ;
        Object[] paramAy = {userid} ;
        return jdbcTemplate.update(sql,paramAy) ;
    }

    //查询部门
    @Override
    public List<Department> selAllDepartment() {
        String sql = "select departmentid,name,introduce,createtime,updatetime from department where del=0 and departmentid <> 5" ;
        Object[] paramAy = {} ;
        return jdbcTemplate.queryList(sql,rs-> MapperUtil.mapper(rs, Department.class),paramAy);
    }

    //修改密码
    @Override
    public boolean updateLogin(Login login) {
        String sql = "update login set psd = ? where userid = ? ";
        Object[] paramAy = {login.getPsd(),login.getUserid()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    //修改密码
    @Override
    public boolean insertOneLogin(Login login) {
        String sql = "insert into login (userid,psd,del) values (?,?,?) ";
        Object[] paramAy = {login.getUserid(),login.getPsd(),login.getDel()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    //查询照片
    @Override
    public User selectImg(String loginUserid) {
        String sql = "select userid ,username,pic from img where userid = ? and del=0";
        Object[] paramAy = {loginUserid} ;
        return (User)jdbcTemplate.queryObject(sql,rs-> MapperUtil.mapper(rs, User.class),paramAy);
    }

    //添加照片
    @Override
    public boolean insertImg(User user) {
        String sql = "insert into img (userid,username,pic,del) values (?,?,?,0) ";
        Object[] paramAy = {user.getUserid(),user.getUsername(),user.getPic()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    //通过职位和部门查询员工
    @Override
    public User selectPos(String positionid, String departmentid) {
        String sql = "select userid,username,positionid,departmentid,sex,email,phone,createtime,introduce,del from user where positionid = ? and departmentid = ? and del=0";
        Object[] paramAy = {positionid,departmentid} ;
        return (User)jdbcTemplate.queryObject(sql,rs-> MapperUtil.mapper(rs, User.class),paramAy);
    }

    //通过邮箱查询员工
    @Override
    public User selectEmail(String email) {
        String sql = "select userid,username,positionid,departmentid,sex,email,phone,createtime,introduce,del from user where email=? and del=0";
        Object[] paramAy = {email} ;
        return (User)jdbcTemplate.queryObject(sql,rs-> MapperUtil.mapper(rs, User.class),paramAy);
    }

    //修改员工部门
    @Override
    public boolean updateDepartment(String userid) {
        String sql = "update user set departmentid = 0 where userid = ? ";
        Object[] paramAy = {userid} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    //通过手机号码查询员工
    @Override
    public User selectPhone(String phone) {
        String sql = "select userid,username,positionid,departmentid,sex,email,phone,createtime,introduce,del from user where phone=? and del=0";
        Object[] paramAy = {phone} ;
        return (User)jdbcTemplate.queryObject(sql,rs-> MapperUtil.mapper(rs, User.class),paramAy);
    }

    //通过id查询个人资料
    @Override
    public User imgSelectById(String loginUserid) {
        String sql = "select u.userid,u.username,u.sex,u.email,u.introduce,u.departmentid,u.positionid,i.pic,d.name departmentname,p.name positionname,u.email,u.phone,u.introduce\n" +
                "  from user u,department d,position p,img i where  u.userid = ?\n" +
                "and u.departmentid=d.departmentid and u.positionid = p.positionid  and u.userid = i.userid and u.del = 0";

        Object[] paramAy = {loginUserid} ;

        return (User)jdbcTemplate.queryObject(sql,rs-> MapperUtil.mapper(rs, User.class),paramAy);
    }

    //修改员工头像
    @Override
    public boolean updateImg(User user) {
        String sql = "update img set pic = ? where userid = ? ";
        Object[] paramAy = {user.getPic(),user.getUserid()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    //添加基本工资
    @Override
    public boolean addWages(User user) {
        String sql = "insert into wages (userid,money,del) values (?,?,0) ";
        Object[] paramAy = {user.getUserid(),user.getMoney()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    //删除头像
    @Override
    public boolean delImg(String userid) {
        String sql = "update img  set del=1 where userid=? " ;
        Object[] paramAy = {userid} ;
        return jdbcTemplate.update(sql,paramAy) ;
    }

    //删除基本工资
    @Override
    public boolean delWages(String userid) {
        String sql = "update wages  set del=1 where userid=? " ;
        Object[] paramAy = {userid} ;
        return jdbcTemplate.update(sql,paramAy) ;
    }

    //查询基本工资
    @Override
    public Wages selWages(String userid) {
        String sql = "select money from wages where userid = ? ";
        Object[] paramAy = {userid} ;
        return (Wages) jdbcTemplate.queryObject(sql,rs-> MapperUtil.mapper(rs, Wages.class),paramAy);
    }

    //修改基本工资
    @Override
    public boolean updateWages(User user) {
        String sql = "update wages set money = ? where userid = ? ";
        Object[] paramAy = {user.getMoney(),user.getUserid()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    //删除发放工资记录
    @Override
    public boolean delWagesDetail(String userid) {
        String sql = "update wagesdetails  set del=1 where userid=? " ;
        Object[] paramAy = {userid} ;
        return jdbcTemplate.update(sql,paramAy) ;
    }

    @Override
    public List<User> imgSelectAll(String departmentid) {
        String sql = "select u.userid,u.username,u.sex,u.email,u.introduce,u.departmentid,u.positionid,i.pic,d.name departmentname,p.name positionname,u.email,u.phone,u.introduce\n" +
                "  from user u,department d,position p,img i where \n" +
                "  u.departmentid = ? and u.departmentid=d.departmentid and u.positionid = p.positionid  and u.userid = i.userid and u.del = 0 ";

        Object[] paramAy = {departmentid} ;

        return jdbcTemplate.queryList(sql,rs-> MapperUtil.mapper(rs, User.class),paramAy);
    }

    //总经理查询联系人
    @Override
    public List<User> csSelectAll() {
        String sql = "select u.userid,u.username,u.sex,u.email,u.introduce,u.departmentid,u.positionid,i.pic,d.name departmentname,p.name positionname,u.email,u.phone,u.introduce\n" +
                "  from user u,department d,position p,img i where \n" +
                "  u.departmentid=d.departmentid and u.positionid = p.positionid  and u.userid = i.userid and u.del = 0 ";

        Object[] paramAy = {} ;

        return jdbcTemplate.queryList(sql,rs-> MapperUtil.mapper(rs, User.class),paramAy);
    }
}
