package com.wanho.java175.reimbursement.service.impl;

import com.wanho.java175.reimbursement.dao.ReimbursementDao;
import com.wanho.java175.reimbursement.dao.impl.ReimbursementDaoImpl;
import com.wanho.java175.reimbursement.pojo.Reimbursement;
import com.wanho.java175.reimbursement.service.ReimbursementService;
import com.wanho.java175.reimbursement.vo.ReimbursementVo;

import java.sql.Date;
import java.util.List;

public class ReimbursementServiceImpl<ReimbursementDAO> implements ReimbursementService {

    private ReimbursementDao reimbursementDao = new ReimbursementDaoImpl() ;



    public boolean insert(ReimbursementVo reimbursementVo) {
        //1.根据id查询  如果id存在  返回false
        ReimbursementVo dbreimbursementVo = reimbursementDao.selectById(reimbursementVo.getId());
        if (dbreimbursementVo!=null){
            return false ;
        }
        //2.processdetails
        reimbursementVo.setStates("0");

       // reimbursementDao.insert(reimbursementVo) ;
        Date reimbursementDate = new Date(new java.util.Date().getTime());

        reimbursementVo.setCreatetime(reimbursementDate);

        return reimbursementDao.insert(reimbursementVo);


    }



    @Override
    public List<Reimbursement> insert() {
        return reimbursementDao.insert();
//        Date reimbursementDate = new Date(new java.util.Date().getTime());
//        Reimbursement reimbursement = new Reimbursement();
//        reimbursement.setCreatetime(reimbursementDate);

//        return reimbursementDao.insert(reimbursement);
    }
}

