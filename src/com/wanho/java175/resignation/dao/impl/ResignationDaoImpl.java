package com.wanho.java175.resignation.dao.impl;

import com.wanho.java175.resignation.dao.ResignationDao;
import com.wanho.java175.resignation.pojo.Resignation;
import com.wanho.java175.resignation.vo.ResignationVo;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;

import java.util.List;

public class ResignationDaoImpl implements ResignationDao {
    private JDBCTemplate jdbcTemplate = new JDBCTemplate() ;

    @Override
    public boolean insert(Resignation resignation) {
        String sql = "INSERT INTO `processdetails` (setid, processid, createtime, starttime, endtime, updatetime, states, title, cont) VALUES\n" +
                "( ?, 2, ?, ?, ?, ?, ?, ?, ?);" ;
        Object[] paramAy = {resignation.getSetid(),resignation.getCreatetime(),resignation.getStarttime(),resignation.getEndtime(),resignation.getUpdatetime(),resignation.getStates(),resignation.getTitle(),resignation.getCont()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    @Override
    public List<Resignation> insert() {
        return null;
    }

    @Override
    public ResignationVo selectById(String id) {
        String sql = "select * from processdetails where id = ?;" ;
        Object[] paramAy = {id} ;
        return (ResignationVo) jdbcTemplate.queryObject(sql, rs-> MapperUtil.mapper(rs,ResignationVo.class),paramAy);
    }
}
