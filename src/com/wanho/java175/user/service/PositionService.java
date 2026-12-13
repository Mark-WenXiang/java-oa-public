package com.wanho.java175.user.service;

import com.wanho.java175.user.pojo.Position;

import java.util.List;

public interface PositionService {
    List<Position> selectAll();

    Position selectOne(String positionid);
}
