package com.wanho.java175.util;

import lombok.extern.slf4j.Slf4j;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * @program: day10-02-JSP-DB-CRUD
 * @description:
 * @author: ChaoFei.Zhang
 * @version: 1.0
 * @create: 2022-09-29 09:49
 */
@Slf4j
public class JDBCTemplate {
    public int queryInt(String sql,Object ... paramAy){
        Connection connection = JDBCUtil.getConnection();
        PreparedStatement pstm = null ;
        ResultSet rs = null ;
        List list = new ArrayList() ;
        try {
            pstm =connection.prepareStatement(sql);
            for (int i = 0; i < paramAy.length; i++) {
                pstm.setObject(i+1,paramAy[i]);
            }
            rs = pstm.executeQuery();
            rs.next() ;
            return rs.getInt(1) ;
        } catch (SQLException e) {
            log.error("SQL 执行异常: " + sql, e);
            throw new RuntimeException("数据库操作失败", e);
        } finally {
            JDBCUtil.close(rs,pstm,connection);
        }
    }

    public List queryList(String sql,RowMapper rowMapper,Object ... paramAy){
        Connection connection = JDBCUtil.getConnection();
        PreparedStatement pstm = null ;
        ResultSet rs = null ;
        List list = new ArrayList() ;
        try {
            pstm =connection.prepareStatement(sql);
            for (int i = 0; i < paramAy.length; i++) {
                pstm.setObject(i+1,paramAy[i]);
            }
            rs = pstm.executeQuery();
            while(rs.next()){
                Object pojo = rowMapper.mapper(rs);
                list.add(pojo) ;
            }
        } catch (SQLException e) {
            log.error("SQL 执行异常: " + sql, e);
            throw new RuntimeException("数据库操作失败", e);
        } finally {
            JDBCUtil.close(rs,pstm,connection);
        }
        return list;
    }


    public Object queryObject(String sql,RowMapper rowMapper,Object ... paramAy){
        List list = this.queryList(sql, rowMapper, paramAy);
        if (list.isEmpty()){
            return null ;
        }
        return list.get(0) ;
    }

    public boolean update(String sql,Object ... paramAy){
        Connection connection = JDBCUtil.getConnection();
        PreparedStatement pstm = null ;
        try {
            pstm =connection.prepareStatement(sql);
            for (int i = 0; i < paramAy.length; i++) {
                pstm.setObject(i+1,paramAy[i]);
            }
            return pstm.executeUpdate()>0 ;
        } catch (SQLException e) {
            log.error("SQL 执行异常: " + sql, e);
            throw new RuntimeException("数据库操作失败", e);
        } finally {
            JDBCUtil.close(null,pstm,connection);
        }
    }
}
