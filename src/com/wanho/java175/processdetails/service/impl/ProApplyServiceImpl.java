package com.wanho.java175.processdetails.service.impl;

import com.wanho.java175.department.dao.DepartmentDao;
import com.wanho.java175.department.dao.impl.DepartmentDaoImpl;
import com.wanho.java175.processdetails.Dao.ProApplyDao;
import com.wanho.java175.processdetails.Dao.impl.ProApplyDaoImpl;
import com.wanho.java175.processdetails.pojo.ProApply;
import com.wanho.java175.processdetails.service.ProApplyService;

import java.util.List;

public class ProApplyServiceImpl implements ProApplyService {

    private ProApplyDao proApplyDao = (ProApplyDao) new ProApplyDaoImpl();

    @Override
    public List<ProApply> selectAll() {
        return proApplyDao.selectAll();
    }
}
