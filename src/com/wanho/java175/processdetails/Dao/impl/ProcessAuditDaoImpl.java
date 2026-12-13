package com.wanho.java175.processdetails.Dao.impl;

import com.wanho.java175.processdetails.Dao.ProcessAuditDao;

import com.wanho.java175.processdetails.pojo.ProApply;
import com.wanho.java175.processdetails.pojo.ProcessAudit;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;

import java.util.List;

public class ProcessAuditDaoImpl implements ProcessAuditDao {
    private JDBCTemplate jdbcTemplate = new JDBCTemplate();

    @Override
    public List<ProcessAudit> selectAll() {

        String sql = "select id,title,setid,processid,createtime,cont,endtime,states from processdetails where states = 0";
        Object[] paramAy = {};
        return jdbcTemplate.queryList(sql,rs -> MapperUtil.mapper(rs, ProApply.class),paramAy);
    }

    @Override
    public boolean agrPro(String id) {
        String sql = "update processdetails  set states=1 where id = ?" ;
        Object[] paramAy = {id} ;
        return jdbcTemplate.update(sql,paramAy) ;
    }

    @Override
    public boolean refPro(String id) {
        String sql = "update processdetails  set states=2 where id = ?" ;
        Object[] paramAy = {id} ;
        return jdbcTemplate.update(sql,paramAy) ;
    }

}
