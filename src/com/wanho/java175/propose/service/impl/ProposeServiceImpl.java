package com.wanho.java175.propose.service.impl;

import com.wanho.java175.propose.pojo.Propose;
import com.wanho.java175.propose.dao.ProposeDao;
import com.wanho.java175.propose.dao.impl.ProposeDaoImpl;
import com.wanho.java175.propose.service.ProposeService;

import java.util.List;

/**
 * @author: 杨光
 */
public class ProposeServiceImpl  implements ProposeService {
    private ProposeDao proposeDao = new ProposeDaoImpl();

    @Override
    public List<Propose> selectAll() {
        return proposeDao.selectAll();
    }

    @Override
    public List<Propose> selectNoStates(String auditStates,String loginUserid) {

        List<Propose> proposeAuditList = proposeDao.selectNoStates(auditStates,loginUserid);

        return proposeAuditList;
    }

    @Override
    public boolean updateStates(String states,int proposeid) {
        return proposeDao.updateStates(states,proposeid);
    }

    @Override
    public List<Propose> selectManager() {
        return proposeDao.selectManager();
    }

    @Override
    public boolean addpropose(Propose propose) {
        return proposeDao.addpropose(propose);
    }
}
