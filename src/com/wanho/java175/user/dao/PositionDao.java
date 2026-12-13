package com.wanho.java175.user.dao;

import com.wanho.java175.user.pojo.Position;

import java.util.List;

public interface PositionDao {
    List<Position> selectAll();

    Position selectOne(String positionid);
}
