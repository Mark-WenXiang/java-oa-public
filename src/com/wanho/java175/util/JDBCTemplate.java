package com.wanho.java175.util;

import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 轻量 JDBC 模板：支持查询、更新、分页和线程绑定事务。
 */
@Slf4j
public class JDBCTemplate {
    private static final ThreadLocal<Connection> TX_CONNECTION = new ThreadLocal<>();
    private static final int MAX_PAGE_SIZE = 200;

    public int queryInt(String sql, Object... paramAy) {
        Connection connection = currentConnection();
        PreparedStatement pstm = null;
        ResultSet rs = null;
        try {
            pstm = connection.prepareStatement(sql);
            bind(pstm, paramAy);
            rs = pstm.executeQuery();
            if (!rs.next()) {
                return 0;
            }
            return rs.getInt(1);
        } catch (SQLException e) {
            log.error("SQL 执行异常: " + sql, e);
            throw new RuntimeException("数据库操作失败", e);
        } finally {
            closeQuietly(rs, pstm, connection);
        }
    }

    public List queryList(String sql, RowMapper rowMapper, Object... paramAy) {
        Connection connection = currentConnection();
        PreparedStatement pstm = null;
        ResultSet rs = null;
        List list = new ArrayList();
        try {
            pstm = connection.prepareStatement(sql);
            bind(pstm, paramAy);
            rs = pstm.executeQuery();
            while (rs.next()) {
                Object pojo = rowMapper.mapper(rs);
                list.add(pojo);
            }
        } catch (SQLException e) {
            log.error("SQL 执行异常: " + sql, e);
            throw new RuntimeException("数据库操作失败", e);
        } finally {
            closeQuietly(rs, pstm, connection);
        }
        return list;
    }

    public Object queryObject(String sql, RowMapper rowMapper, Object... paramAy) {
        List list = this.queryList(sql, rowMapper, paramAy);
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    public boolean update(String sql, Object... paramAy) {
        Connection connection = currentConnection();
        PreparedStatement pstm = null;
        try {
            pstm = connection.prepareStatement(sql);
            bind(pstm, paramAy);
            return pstm.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("SQL 执行异常: " + sql, e);
            throw new RuntimeException("数据库操作失败", e);
        } finally {
            closeQuietly(null, pstm, connection);
        }
    }

    @SuppressWarnings("unchecked")
    public <T> PageResult<T> queryPage(String dataSql, String countSql, RowMapper rowMapper,
                                       int pageNo, int pageSize, Object... paramAy) {
        Object[] params = paramAy == null ? new Object[0] : paramAy;
        int size = Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
        int total = queryInt(countSql, params);
        if (total == 0) {
            return new PageResult<>(1, size, 0, Collections.<T>emptyList());
        }
        int totalPages = (total + size - 1) / size;
        int page = Math.min(Math.max(pageNo, 1), totalPages);
        Object[] pageParams = Arrays.copyOf(params, params.length + 2);
        pageParams[params.length] = size;
        pageParams[params.length + 1] = (page - 1) * size;
        List<T> list = (List<T>) queryList(dataSql + " LIMIT ? OFFSET ?", rowMapper, pageParams);
        return new PageResult<>(page, size, total, list);
    }

    public <T> T executeInTransaction(TransactionCallback<T> callback) {
        if (TX_CONNECTION.get() != null) {
            try {
                return callback.execute();
            } catch (Exception e) {
                throw wrap(e);
            }
        }

        Connection connection = JDBCUtil.getConnection();
        boolean autoCommit = true;
        try {
            autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            TX_CONNECTION.set(connection);
            T result = callback.execute();
            connection.commit();
            return result;
        } catch (Exception e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                log.error("事务回滚失败", rollbackError);
            }
            throw wrap(e);
        } finally {
            TX_CONNECTION.remove();
            try {
                connection.setAutoCommit(autoCommit);
            } catch (SQLException e) {
                log.warn("恢复自动提交失败", e);
            }
            JDBCUtil.close(null, null, connection);
        }
    }

    private Connection currentConnection() {
        Connection bound = TX_CONNECTION.get();
        return bound != null ? bound : JDBCUtil.getConnection();
    }

    private void bind(PreparedStatement pstm, Object[] paramAy) throws SQLException {
        if (paramAy == null) {
            return;
        }
        for (int i = 0; i < paramAy.length; i++) {
            pstm.setObject(i + 1, paramAy[i]);
        }
    }

    private void closeQuietly(ResultSet rs, PreparedStatement pstm, Connection connection) {
        boolean inTransaction = connection != null && connection == TX_CONNECTION.get();
        JDBCUtil.close(rs, pstm, inTransaction ? null : connection);
    }

    private RuntimeException wrap(Exception e) {
        if (e instanceof RuntimeException) {
            return (RuntimeException) e;
        }
        return new AppException(500, "事务执行失败", e);
    }
}
