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
        try {
            InputStream is = JDBCUtil.class.getClassLoader().getResourceAsStream("jdbc.properties") ;
            Properties prop = new Properties();
            prop.load(is);
            dataSource = BasicDataSourceFactory.createDataSource(prop);
        } catch (Exception e) {
            log.error("操作异常", e);
        }
    }

    public static Connection getConnection(){
        try {
            return dataSource.getConnection() ;
        } catch (SQLException e) {
            log.error("操作异常", e);
            return null ;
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
