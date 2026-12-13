package com.wanho.java175.reimbursement.dao;

import com.wanho.java175.reimbursement.pojo.Reimbursement;
import com.wanho.java175.reimbursement.vo.ReimbursementVo;

import java.util.List;

public interface ReimbursementDao {
    boolean insert(Reimbursement reimbursement) ;

    List<Reimbursement> insert();
    ReimbursementVo selectById(String id) ;

}
