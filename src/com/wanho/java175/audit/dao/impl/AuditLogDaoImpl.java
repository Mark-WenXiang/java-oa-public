package com.wanho.java175.audit.dao.impl;

import com.wanho.java175.audit.dao.AuditLogDao;
import com.wanho.java175.audit.pojo.AuditLog;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;
import com.wanho.java175.util.PageResult;

public class AuditLogDaoImpl implements AuditLogDao {
    private JDBCTemplate jdbcTemplate = new JDBCTemplate();

    @Override
    public boolean insert(AuditLog log) {
        String sql = "insert into audit_log (userid,method,uri,status,duration_ms,ip,user_agent) values (?,?,?,?,?,?,?)";
        return jdbcTemplate.update(sql,
                log.getUserid(), log.getMethod(), log.getUri(), log.getStatus(),
                log.getDurationMs(), log.getIp(), log.getUserAgent());
    }

    @Override
    public PageResult<AuditLog> selectPage(int pageNo, int pageSize) {
        String dataSql = "select id,userid,method,uri,status,"
                + "duration_ms as durationMs,ip,user_agent as userAgent,created_at as createdAt "
                + "from audit_log order by id desc";
        String countSql = "select count(*) from audit_log";
        return jdbcTemplate.queryPage(dataSql, countSql,
                rs -> MapperUtil.mapper(rs, AuditLog.class), pageNo, pageSize);
    }
}
