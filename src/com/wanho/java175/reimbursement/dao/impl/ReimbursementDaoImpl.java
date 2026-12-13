package com.wanho.java175.reimbursement.dao.impl;

import com.wanho.java175.reimbursement.dao.ReimbursementDao;
import com.wanho.java175.reimbursement.pojo.Reimbursement;
import com.wanho.java175.reimbursement.vo.ReimbursementVo;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;

import java.util.List;

public class ReimbursementDaoImpl implements ReimbursementDao {
    private JDBCTemplate jdbcTemplate = new JDBCTemplate() ;
    @Override
    public boolean insert(Reimbursement reimbursement) {
        String sql = "INSERT INTO `processdetails` (setid, processid, createtime, starttime, Endtime, updatetime, states, title, cont) VALUES\n" +
                "( ?, 1, ?, ?, ?, ?, ?, ?, ?);" ;
        Object[] paramAy = {reimbursement.getSetid(),reimbursement.getCreatetime(),reimbursement.getStarttime(),reimbursement.getEndtime(),reimbursement.getUpdatetime(),reimbursement.getStates(),reimbursement.getTitle(),reimbursement.getCont()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    @Override
    public List<Reimbursement> insert() {
        return null;
    }

    @Override
    public ReimbursementVo selectById(String id) {
        String sql = "select * from processdetails where id = ?;" ;
        Object[] paramAy = {id} ;
        return (ReimbursementVo) jdbcTemplate.queryObject(sql, rs->MapperUtil.mapper(rs,ReimbursementVo.class),paramAy);
    }
}
