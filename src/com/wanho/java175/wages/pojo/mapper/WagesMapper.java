package com.wanho.java175.wages.pojo.mapper;

import com.wanho.java175.util.MapperUtil;
import com.wanho.java175.util.RowMapper;
import com.wanho.java175.wages.pojo.Wages;

import java.sql.ResultSet;

/**
 * @author: 杨光
 */
public class WagesMapper implements RowMapper {
    @Override
    public Object mapper(ResultSet rs) {
        return MapperUtil.mapper(rs,Wages.class);
    }
}
