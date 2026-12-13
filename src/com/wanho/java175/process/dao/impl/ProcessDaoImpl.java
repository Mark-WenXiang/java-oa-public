package com.wanho.java175.process.dao.impl;

import com.wanho.java175.process.dao.ProcessDao;
import com.wanho.java175.process.pojo.Processdetails;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;


import java.util.List;

public class ProcessDaoImpl implements ProcessDao {

    private JDBCTemplate jdbcTemplate = new JDBCTemplate() ;

    @Override
    public List<Processdetails> selectAll() {
        String sql = "select id, setid, processid, createtime,starttime,endtime,updatetime,states,title,cont from processdetails" ;
        Object[] paramAy = {} ;
        return jdbcTemplate.queryList(sql, rs-> MapperUtil.mapper(rs,Processdetails.class),paramAy);
    }
}
