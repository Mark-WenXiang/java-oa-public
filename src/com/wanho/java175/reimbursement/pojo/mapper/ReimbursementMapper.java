package com.wanho.java175.reimbursement.pojo.mapper;

import com.wanho.java175.reimbursement.vo.ReimbursementVo;
import com.wanho.java175.util.MapperUtil;
import com.wanho.java175.util.RowMapper;

import java.sql.ResultSet;

public class ReimbursementMapper implements RowMapper {
    @Override
    public Object mapper(ResultSet rs) {
        return MapperUtil.mapper(rs, ReimbursementVo.class);
    }
}
