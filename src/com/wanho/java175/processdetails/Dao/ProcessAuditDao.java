package com.wanho.java175.processdetails.Dao;

import com.wanho.java175.processdetails.pojo.ProApply;
import com.wanho.java175.processdetails.pojo.ProcessAudit;

import java.util.List;

public interface ProcessAuditDao {

    List<ProcessAudit> selectAll();


    boolean agrPro(String id);

    boolean refPro(String id);
}
