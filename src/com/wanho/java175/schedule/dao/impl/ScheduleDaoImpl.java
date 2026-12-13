package com.wanho.java175.schedule.dao.impl;

import com.wanho.java175.schedule.dao.ScheduleDao;
import com.wanho.java175.schedule.pojo.Schedule;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;

import java.util.List;

public class ScheduleDaoImpl implements ScheduleDao {

    private JDBCTemplate jdbcTemplate = new JDBCTemplate();

    @Override
    public boolean add(Schedule schedule) {
        String sql = "insert into schedule (userid,title,cont,day,time) values (?,?,?,?,?) ";
        Object[] paramAy = {schedule.getUserid(),schedule.getTitle(),schedule.getCont(),schedule.getDay(),schedule.getTime()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    @Override
    public List<Schedule> selectAll(String loginUserid) {
        // 原写法语义为“取该用户最近 6 条日程”，但依赖两个 MySQL 8.0 已不兼容的特性：
        // 1) GROUP BY ... DESC 在 8.0 被移除；2) ONLY_FULL_GROUP_BY 下 select 非聚合列报错。
        // 改为 ORDER BY 实现同样的“最新优先取 6 条”，兼容 5.5/5.7/8.0。
        String sql = "select title ,cont,day,time from schedule where userid = ? order by day desc,time desc limit 6 ";
        Object[] paramAy = {loginUserid} ;
        return jdbcTemplate.queryList(sql, rs-> MapperUtil.mapper(rs, Schedule.class),paramAy);
    }
}
