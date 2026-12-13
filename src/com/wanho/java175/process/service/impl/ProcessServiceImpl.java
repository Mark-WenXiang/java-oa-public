package com.wanho.java175.process.service.impl;

import com.wanho.java175.process.dao.ProcessDao;
import com.wanho.java175.process.dao.impl.ProcessDaoImpl;
import com.wanho.java175.process.pojo.Processdetails;
import com.wanho.java175.process.service.ProcessService;

import java.util.List;

public class ProcessServiceImpl implements ProcessService {

    private ProcessDao processDao = new ProcessDaoImpl();

    @Override
    public List<Processdetails> selectAll() {
        return processDao.selectAll();
    }
}
