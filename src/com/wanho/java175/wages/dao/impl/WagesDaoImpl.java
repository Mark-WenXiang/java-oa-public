package com.wanho.java175.wages.dao.impl;

import com.wanho.java175.user.pojo.Position;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;
import com.wanho.java175.wages.dao.WagesDao;
import com.wanho.java175.wages.pojo.Wages;
import com.wanho.java175.wages.pojo.mapper.WagesMapper;

import java.sql.Date;
import java.util.List;

public class WagesDaoImpl implements WagesDao {
    private JDBCTemplate jdbcTemplate = new JDBCTemplate() ;

    @Override
    public List<Wages> selectAll() {
        String sql = "select wagesid, w.userid,u.username, money, overtimepay,bonus,p.name positionname\n" +
                "from wages w,user u,position p where w.userid = u.userid and u.positionid=p.positionid and w.del=0" ;
        Object[] paramAy = {} ;
        return jdbcTemplate.queryList(sql, new WagesMapper(),paramAy);
    }


    @Override
    public List<Wages> selectNoPay(int year, int month) {
        String sql = "select w.wagesid,w.userid,w.money,w.overtimepay,w.bonus,p.name positionname,u.username from wages w,position p,user u\n" +
                "where w.userid not in((select w.userid id from wages left outer  join wagesdetails w on wages.userid = w.userid\n" +
                "                     where YEAR(paytime)=?  and MONTH(paytime) = ?) )\n" +
                "and u.positionid=p.positionid and u.userid = w.userid and w.del=0\n" ;
        Object[] paramAy = {year,month} ;
        return jdbcTemplate.queryList(sql,new WagesMapper(),paramAy);
    }

    @Override
    public List<Wages> selectAllPay() {
        String sql = "select w.payid, w.userid,u.username, p.name positionname,w.paywages,w.paytime\n" +
                "from wagesdetails w,user u,position p where w.userid = u.userid and u.positionid=p.positionid and w.del=0\n" ;
        Object[] paramAy = {} ;
        return jdbcTemplate.queryList(sql, new WagesMapper(),paramAy);
    }

    @Override
    public List<Wages> selectById(String loginUserid) {
        String sql = "select w.payid, w.userid,u.username, p.name positionname,w.paywages,w.paytime\n" +
                "from wagesdetails w,user u,position p where w.userid = u.userid and u.positionid=p.positionid\n" +
                "and w.userid = ? and w.del=0" ;
        Object[] paramAy = {loginUserid} ;
        return jdbcTemplate.queryList(sql, new WagesMapper(),paramAy);
    }

    @Override
    public boolean insertPay(String userid, int paywages, Date time) {
        String sql = "insert into wagesdetails (payid,userid,paywages,paytime,del) values(null,?,?,?,0)";
        Object[] paramAy = {userid,paywages,time} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    @Override
    public List<Wages> selectMoney(String userid) {
        String sql = "select w.userid,u.username,w.money,w.overtimepay,w.bonus,p.name positionname from wages w ,position p,user u where w.userid = u.userid and u.positionid = p.positionid and w.userid = ? and w.del=0" ;
        Object[] paramAy = {userid} ;
        return jdbcTemplate.queryList(sql, new WagesMapper(),paramAy);
    }

    @Override
    public boolean updateWages(Wages wages) {
        String sql = "update wages set money=?,overtimepay=?,bonus=? where userid = ?";
        Object[] paramAy = {wages.getMoney(),wages.getOvertimepay(),wages.getBonus(),wages.getUserid()} ;
        return jdbcTemplate.update(sql,paramAy);
    }
}
