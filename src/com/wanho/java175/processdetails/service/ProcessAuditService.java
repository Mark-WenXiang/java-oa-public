package com.wanho.java175.processdetails.service;


import com.wanho.java175.processdetails.pojo.ProcessAudit;

import java.util.List;

public interface ProcessAuditService {
    List<ProcessAudit> selectAll();
//    boolean delOne(String userid);

    boolean agrPro(String id);
    boolean refPro(String id);

}
