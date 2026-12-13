package com.wanho.java175.propose.dao;

import com.wanho.java175.propose.pojo.Propose;

import java.util.List;

/**
 * @author: 杨光
 */
public interface ProposeDao {
    List<Propose> selectAll();

    List<Propose> selectNoStates(String auditStates,String loginUserid);

    boolean updateStates(String states,int proposeid);

    List<Propose> selectManager();

    boolean addpropose(Propose propose);
}
