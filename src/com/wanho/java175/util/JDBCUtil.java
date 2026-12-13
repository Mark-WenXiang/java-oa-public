package com.wanho.java175.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.dbcp.BasicDataSourceFactory;

import javax.sql.DataSource;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

/**
 * @program: day10-02-JSP-DB-CRUD
 * @description:
 * @author: ChaoFei.Zhang
 * @version: 1.0
 * @create: 2022-09-29 09:41
 */
// ctrl+ shift + t
@Slf4j
public class JDBCUtil {
    private static DataSource dataSource ;

    static {
        try (InputStream is = JDBCUtil.class.getClassLoader().getResourceAsStream("jdbc.properties")) {
            if (is == null) {
                throw new IllegalStateException("jdbc.properties 未找到");
            }
            Properties prop = new Properties();
            prop.load(is);
            dataSource = BasicDataSourceFactory.createDataSource(prop);
        } catch (Exception e) {
            log.error("初始化数据库连接池失败", e);
        }
    }

    public static Connection getConnection(){
        if (dataSource == null) {
            throw new IllegalStateException("数据库连接池未初始化，请检查 jdbc.properties");
        }
        try {
            return dataSource.getConnection() ;
        } catch (SQLException e) {
            log.error("获取数据库连接失败", e);
            throw new IllegalStateException("获取数据库连接失败", e);
        }
    }

    public static void close(ResultSet rs, PreparedStatement pstm,Connection conn){
        try {
            if (rs!=null)
            rs.close();
        } catch (SQLException e) {
            log.error("操作异常", e);
        }
        try {
            if (pstm!=null)
                pstm.close();
        } catch (SQLException e) {
            log.error("操作异常", e);
        }
        try {
            if (conn!=null)
                conn.close();
        } catch (SQLException e) {
            log.error("操作异常", e);
        }
    }

}
