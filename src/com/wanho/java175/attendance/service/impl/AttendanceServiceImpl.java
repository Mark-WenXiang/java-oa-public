package com.wanho.java175.attendance.service.impl;

import com.wanho.java175.attendance.dao.AttendanceDao;
import com.wanho.java175.attendance.dao.impl.AttendanceDaoImpl;
import com.wanho.java175.attendance.pojo.Attendance;
import com.wanho.java175.attendance.service.AttendanceService;

import java.util.List;


public class AttendanceServiceImpl implements AttendanceService {
    private AttendanceDao attendanceDao = new AttendanceDaoImpl();

    @Override
    public boolean addMorning(Attendance attendance) {

       List<Attendance> attendances=  attendanceDao.selectByToday(attendance);

       if(attendances.isEmpty()){
           return attendanceDao.addMorning(attendance);
       }

       return false;

    }

    @Override
    public boolean update(Attendance attendance) {

            return attendanceDao.update(attendance);

    }

    @Override
    public List<Attendance> selectAllById(String userid) {
        return attendanceDao.selectAllById(userid);
    }

    @Override
    public List<Attendance> selectByTodayId(Attendance attendance) {
        List<Attendance> attendances=  attendanceDao.selectByToday(attendance);
        return attendances;
    }


}
