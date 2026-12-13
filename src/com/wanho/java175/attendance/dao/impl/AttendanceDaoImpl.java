package com.wanho.java175.attendance.dao.impl;

import com.wanho.java175.attendance.dao.AttendanceDao;
import com.wanho.java175.attendance.pojo.Attendance;
import com.wanho.java175.department.pojo.Department;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;

import java.util.List;


public class AttendanceDaoImpl implements AttendanceDao {

    private JDBCTemplate jdbcTemplate = new JDBCTemplate();

    @Override
    public boolean addMorning(Attendance attendance) {
        String sql = "insert into attendance (userid,ymd,morning,afternoon,states) values(?,?,?,?,?)";
        Object[] paramAy = {attendance.getUserid(),attendance.getYmd(),attendance.getMorning(),attendance.getAfternoon(),attendance.getStates()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    @Override
    public List<Attendance> selectByToday(Attendance attendance) {
        String sql = "select userid from attendance where userid=? and ymd = ?";
        Object[] paramAy = {attendance.getUserid(),attendance.getYmd()};
        return jdbcTemplate.queryList(sql, rs -> MapperUtil.mapper(rs, Attendance.class), paramAy);
    }

    @Override
    public boolean update(Attendance attendance) {
        String sql = "update  attendance set afternoon = ? where userid = ? and ymd = ? and statesa = ? ";
        Object[] paramAy = {attendance.getAfternoon(),attendance.getUserid(),attendance.getYmd(),attendance.getStatesa()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    @Override
    public List<Attendance> selectAllById(String userid) {
        String sql = "select ymd,statesa,states, YEAR(ymd) year,\n" +
                "       MONTH(ymd) month,\n" +
                "       DAY(ymd) day from attendance where userid=? ";
        Object[] paramAy = {userid};
        return jdbcTemplate.queryList(sql, rs -> MapperUtil.mapper(rs, Attendance.class), paramAy);
    }
}
