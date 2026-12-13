package com.wanho.java175.audit.service;

import com.wanho.java175.audit.dao.AuditLogDao;
import com.wanho.java175.audit.dao.impl.AuditLogDaoImpl;
import com.wanho.java175.audit.pojo.AuditLog;
import com.wanho.java175.util.PageResult;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 审计日志：请求线程只负责投递，落库在单线程守护队列中异步完成。
 */
@Slf4j
public final class AuditLogService {
    private static final AuditLogDao DAO = new AuditLogDaoImpl();
    private static final ExecutorService EXECUTOR = new ThreadPoolExecutor(
            1, 1, 0L, TimeUnit.MILLISECONDS,
            new ArrayBlockingQueue<>(1000),
            runnable -> {
                Thread thread = new Thread(runnable, "oa-audit-log");
                thread.setDaemon(true);
                return thread;
            },
            new ThreadPoolExecutor.DiscardPolicy());

    private AuditLogService() {
    }

    public static void record(AuditLog auditLog) {
        if (auditLog == null) {
            return;
        }
        try {
            EXECUTOR.execute(() -> {
                try {
                    DAO.insert(auditLog);
                } catch (Exception e) {
                    log.warn("审计日志写入失败: {}", e.toString());
                }
            });
        } catch (RejectedExecutionException e) {
            log.warn("审计日志队列已满，本次记录被丢弃");
        }
    }

    public static PageResult<AuditLog> queryPage(int pageNo, int pageSize) {
        int safeSize = Math.min(Math.max(pageSize, 1), 100);
        return DAO.selectPage(Math.max(pageNo, 1), safeSize);
    }
}
