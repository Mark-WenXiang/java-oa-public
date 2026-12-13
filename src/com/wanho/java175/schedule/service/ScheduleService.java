package com.wanho.java175.schedule.service;

import com.wanho.java175.schedule.pojo.Schedule;

import java.util.List;

public interface ScheduleService {
    boolean add(Schedule schedule);

    List<Schedule> selectAll(String loginUserid);
}
