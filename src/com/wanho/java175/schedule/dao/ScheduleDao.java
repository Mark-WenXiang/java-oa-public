package com.wanho.java175.schedule.dao;

import com.wanho.java175.schedule.pojo.Schedule;

import java.util.List;

public interface ScheduleDao {
    boolean add(Schedule schedule);

    List<Schedule> selectAll(String loginUserid);
}
