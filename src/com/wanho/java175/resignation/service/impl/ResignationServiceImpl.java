package com.wanho.java175.resignation.service.impl;


import com.wanho.java175.resignation.dao.ResignationDao;
import com.wanho.java175.resignation.dao.impl.ResignationDaoImpl;
import com.wanho.java175.resignation.pojo.Resignation;
import com.wanho.java175.resignation.service.ResignationService;
import com.wanho.java175.resignation.vo.ResignationVo;

import java.sql.Date;
import java.util.List;

public class ResignationServiceImpl implements ResignationService {
    private ResignationDao resignationDao = new ResignationDaoImpl() ;

    @Override
    public boolean insert(ResignationVo resignationVo) {
        //1.根据id查询  如果id存在  返回false
        ResignationVo dbresignationVo = resignationDao.selectById(resignationVo.getId());
        if (dbresignationVo!=null){
            return false ;
        }
        //2.processdetails

        resignationVo.setStates("0");


        // reimbursementDao.insert(reimbursementVo) ;
        Date resignationDate = new Date(new java.util.Date().getTime());

        resignationVo.setCreatetime(resignationDate);

        return resignationDao.insert(resignationVo);
    }

    @Override
    public List<Resignation> insert() {
        return resignationDao.insert();

    }
}
