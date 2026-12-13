package com.wanho.java175.user.service.impl;

import com.wanho.java175.user.dao.PositionDao;
import com.wanho.java175.user.dao.impl.PositionDaoImpl;
import com.wanho.java175.user.pojo.Position;
import com.wanho.java175.user.service.PositionService;

import java.util.List;

public class PositionServiceImpl implements PositionService {
    private PositionDao positionDao = new PositionDaoImpl();

    @Override
    public List<Position> selectAll() {
        return positionDao.selectAll();
    }

    @Override
    public Position selectOne(String positionid) {
        return positionDao.selectOne(positionid);
    }
}
