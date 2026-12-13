package com.wanho.java175.propose.service;

import com.wanho.java175.propose.pojo.Propose;

import java.util.List;

/**
 * @author: 杨光
 */
public interface ProposeService {
    List<Propose> selectAll();

    List<Propose> selectNoStates(String auditStates,String loginUserid);

    boolean updateStates(String states,int proposeid);

    List<Propose> selectManager();

    boolean addpropose(Propose propose);
}
