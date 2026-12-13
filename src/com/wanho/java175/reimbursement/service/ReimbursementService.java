package com.wanho.java175.reimbursement.service;

import com.wanho.java175.reimbursement.pojo.Reimbursement;
import com.wanho.java175.reimbursement.vo.ReimbursementVo;

import java.util.List;

public interface ReimbursementService {


    boolean insert(ReimbursementVo reimbursementVo);


    List<Reimbursement> insert();


}
