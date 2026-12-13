package com.wanho.java175.audit.dao;

import com.wanho.java175.audit.pojo.AuditLog;
import com.wanho.java175.util.PageResult;

public interface AuditLogDao {
    boolean insert(AuditLog log);

    PageResult<AuditLog> selectPage(int pageNo, int pageSize);
}
