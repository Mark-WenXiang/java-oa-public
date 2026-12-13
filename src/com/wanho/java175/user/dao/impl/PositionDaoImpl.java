package com.wanho.java175.user.dao.impl;

import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.user.dao.PositionDao;
import com.wanho.java175.user.pojo.Position;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;

import java.util.List;

public class PositionDaoImpl implements PositionDao {
    private JDBCTemplate jdbcTemplate = new JDBCTemplate();

    @Override
    public List<Position> selectAll() {
        String sql = "select positionid , name from position" ;
        Object[] paramAy = {} ;
        return jdbcTemplate.queryList(sql,rs-> MapperUtil.mapper(rs, Position.class),paramAy);
    }

    @Override
    public Position selectOne(String positionid) {
        String sql = "select positionid,name from position where positionid = ? ";
        Object[] paramAy = {positionid} ;
        return (Position)jdbcTemplate.queryObject(sql, rs -> MapperUtil.mapper(rs,Login.class),paramAy);
    }
}
