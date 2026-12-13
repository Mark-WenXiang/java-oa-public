package com.wanho.java175.schedule.service.impl;

import com.wanho.java175.schedule.dao.ScheduleDao;
import com.wanho.java175.schedule.dao.impl.ScheduleDaoImpl;
import com.wanho.java175.schedule.pojo.Schedule;
import com.wanho.java175.schedule.service.ScheduleService;

import java.util.List;

public class ScheduleServiceImpl implements ScheduleService {

    ScheduleDao scheduleDao = new ScheduleDaoImpl();

    @Override
    public boolean add(Schedule schedule) {
        return scheduleDao.add(schedule);
    }

    @Override
    public List<Schedule> selectAll(String loginUserid) {
        return scheduleDao.selectAll(loginUserid);
    }
}
