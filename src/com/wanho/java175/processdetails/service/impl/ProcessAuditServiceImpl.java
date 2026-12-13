package com.wanho.java175.processdetails.service.impl;

import com.wanho.java175.processdetails.Dao.ProApplyDao;
import com.wanho.java175.processdetails.Dao.ProcessAuditDao;
import com.wanho.java175.processdetails.Dao.impl.ProApplyDaoImpl;
import com.wanho.java175.processdetails.Dao.impl.ProcessAuditDaoImpl;
import com.wanho.java175.processdetails.pojo.ProApply;
import com.wanho.java175.processdetails.pojo.ProcessAudit;
import com.wanho.java175.processdetails.service.ProcessAuditService;

import java.util.List;

public class ProcessAuditServiceImpl implements ProcessAuditService {


    private ProcessAuditDao processAuditDao = (ProcessAuditDao) new ProcessAuditDaoImpl();

    @Override
    public List<ProcessAudit> selectAll() {
        return processAuditDao.selectAll();
    }

    @Override
    public boolean agrPro(String id) {
        return processAuditDao.agrPro(id);
    }

    @Override
    public boolean refPro(String id) {
        return processAuditDao.refPro(id);
    }


}
