package com.wanho.java175.attendance.service;

import com.wanho.java175.attendance.pojo.Attendance;

import java.util.List;

public interface AttendanceService {
    boolean addMorning(Attendance attendance);


    boolean update(Attendance attendance);

    List<Attendance> selectAllById(String userid);

    List<Attendance> selectByTodayId(Attendance attendance);
}
