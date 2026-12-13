package com.wanho.java175.attendance.dao;

import com.wanho.java175.attendance.pojo.Attendance;

import java.util.List;

public interface AttendanceDao {
    boolean addMorning(Attendance attendance);

    List<Attendance> selectByToday(Attendance attendance);

    boolean update(Attendance attendance);

    List<Attendance> selectAllById(String userid);
}
