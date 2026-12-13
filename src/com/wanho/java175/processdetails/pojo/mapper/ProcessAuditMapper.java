package com.wanho.java175.processdetails.pojo.mapper;


import com.wanho.java175.processdetails.vo.ProApplyVo;
import com.wanho.java175.processdetails.vo.ProcessAuditVo;
import com.wanho.java175.util.MapperUtil;
import com.wanho.java175.util.RowMapper;

import java.sql.ResultSet;

public class ProcessAuditMapper implements RowMapper {
    @Override
    public Object mapper(ResultSet rs) {
        return MapperUtil.mapper(rs, ProcessAuditVo.class);
    }
}
