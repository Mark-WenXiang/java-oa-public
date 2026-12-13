package com.wanho.java175.processdetails.Dao.impl;

import com.wanho.java175.department.pojo.Department;
import com.wanho.java175.processdetails.Dao.ProApplyDao;
import com.wanho.java175.processdetails.pojo.ProApply;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;

import java.util.List;

public class ProApplyDaoImpl implements ProApplyDao {
    private JDBCTemplate jdbcTemplate = new JDBCTemplate();

    @Override
    public List<ProApply> selectAll() {
        String sql = "select id,title,setid,processid,createtime,states,cont \n" +
                "from processdetails";
        Object[] paramAy = {};
        return jdbcTemplate.queryList(sql,rs -> MapperUtil.mapper(rs,ProApply.class),paramAy);
    }
}
