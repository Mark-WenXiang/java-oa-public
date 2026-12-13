package com.wanho.java175.email.dao.impl;

import com.wanho.java175.attendance.pojo.Attendance;
import com.wanho.java175.email.dao.EmailDao;
import com.wanho.java175.email.pojo.Email;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;

import java.util.List;

public class EmailDaoImpl implements EmailDao {

    private JDBCTemplate jdbcTemplate = new JDBCTemplate();

    @Override
    public List<Email> selectEmailById(String userid) {
        String sql = " select emailid,setmail,getemail,title,cont,createday,createtime,states from email where getemail = (select email\n" +
                "                                      from user where userid = ?) and states!='2' order by createday,createtime desc; ";
        Object[] paramAy = {userid};
        return jdbcTemplate.queryList(sql, rs -> MapperUtil.mapper(rs, Email.class), paramAy);
    }

    @Override
    public Email selectEmailNoRead(String userid) {
        String sql = " select COUNT(*) noRead from email\n" +
                "where getemail = (select email from user where userid = ?)\n" +
                "and states = '0'; ";
        Object[] paramAy = {userid};
        return (Email) jdbcTemplate.queryObject(sql, rs -> MapperUtil.mapper(rs, Email.class), paramAy);
    }

    @Override
    public List<Email> selectSearch(String sch, String userid) {
        String sql = " select emailid,setmail,getemail,title,cont,createday,createtime,states\n" +
                "from email e where getemail = (select email from user where userid = ?)\n" +
                "and (e.setmail like ? or title like ? or cont like ? ) order by createday,createtime desc";
        String pattern = "%" + sch + "%";
        Object[] paramAy = {userid, pattern, pattern, pattern};
        return jdbcTemplate.queryList(sql, rs -> MapperUtil.mapper(rs, Email.class), paramAy);
    }

    @Override
    public List<User> selectGetEmail(String getemail) {
        String sql = " select userid,username\n" +
                "from user where email = ?";
        Object[] paramAy = {getemail};
        return jdbcTemplate.queryList(sql, rs -> MapperUtil.mapper(rs, User.class), paramAy);
    }

    @Override
    public boolean sendEmail(Email email) {
        String sql = "insert into email (setmail,getemail,title,cont,createday,createtime,states) values (?,?,?,?,?,?,?) ";
        Object[] paramAy = {email.getSetmail(),email.getGetemail(),email.getTitle(),email.getCont(),email.getCreateday(),email.getCreatetime(),email.getStates()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    @Override
    public Email selectMyEmail(String userid) {
        String sql = " select email setmail from  user where userid = ? ";
        Object[] paramAy = {userid};
        return (Email) jdbcTemplate.queryObject(sql, rs -> MapperUtil.mapper(rs, Email.class), paramAy);
    }

    @Override
    public List<Email> selectDelEmailById(String userid) {
        String sql = " select emailid,setmail,getemail,title,cont,createday,createtime,states from email where getemail = (select email\n" +
                "                                      from user where userid = ?) and states ='2' order by createday,createtime desc; ";
        Object[] paramAy = {userid};
        return jdbcTemplate.queryList(sql, rs -> MapperUtil.mapper(rs, Email.class), paramAy);
    }

    @Override
    public Email selectEmailDel(String userid) {
        String sql = " select COUNT(*) noRead from email\n" +
                "where getemail = (select email from user where userid = ?)\n" +
                "and states = '2'; ";
        Object[] paramAy = {userid};
        return (Email) jdbcTemplate.queryObject(sql, rs -> MapperUtil.mapper(rs, Email.class), paramAy);
    }

    @Override
    public boolean updateStates(long emailid) {
        String sql = "update  email set states='1' where emailid= ? " ;
        Object[] paramAy = {emailid} ;
        return jdbcTemplate.update(sql,paramAy) ;
    }

    @Override
    public boolean delF(long emailid) {
        String sql = "update email  set states='2' where emailid=? " ;
        Object[] paramAy = {emailid} ;
        return jdbcTemplate.update(sql,paramAy) ;
    }


}
