package com.wanho.java175.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.beanutils.PropertyUtils;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;

/**
 * @program: jpetstore
 * @description:
 * @author: ChaoFei.Zhang
 * @version: 1.0
 * @create: 2022-10-08 18:42
 */
@Slf4j
public class MapperUtil {
    public static Object mapper(ResultSet rs,Class cls){
        try {
            //1.获得查询结果集的头信息   查询结果的表头
            ResultSetMetaData rsmd = rs.getMetaData();
            //2.通过反射 调用cls 默认无参构造方法进行实例化  new ItemVo()
            Object instance = cls.newInstance();
            //3.根据查询结果集  映射 pojo  或 vo 中同名属性 自动赋值
            for (int i = 1; i <= rsmd.getColumnCount(); i++) {
                //获得查询结果集的列名
                String columnLabel = rsmd.getColumnLabel(i);
                Class<?> propertyType = PropertyUtils.getPropertyType(instance, columnLabel);
                if (propertyType != null) {
                    //java.sql 时间类型统一走对应 rs.getXxx 取值 + PropertyUtils 直接调 setter：
                    //本环境 MySQL 驱动对 datetime/timestamp 列 rs.getObject 返回字符串，BeanUtils
                    //的 SqlDate/SqlTime/SqlTimestamp 转换器要么 null 报 No value specified，
                    //要么按字符串 valueOf 解析失败（String must be in JDBC format）。
                    //用 rs.getDate/getTime/getTimestamp 由驱动做正确类型转换，null 也安全。
                    if (java.sql.Date.class.isAssignableFrom(propertyType)) {
                        java.sql.Date dateValue = rs.getDate(i);
                        if (dateValue != null) {
                            PropertyUtils.setProperty(instance, columnLabel, dateValue);
                        }
                        continue;
                    }
                    if (java.sql.Time.class.isAssignableFrom(propertyType)) {
                        java.sql.Time timeValue = rs.getTime(i);
                        if (timeValue != null) {
                            PropertyUtils.setProperty(instance, columnLabel, timeValue);
                        }
                        continue;
                    }
                    if (java.sql.Timestamp.class.isAssignableFrom(propertyType)) {
                        java.sql.Timestamp tsValue = rs.getTimestamp(i);
                        if (tsValue != null) {
                            PropertyUtils.setProperty(instance, columnLabel, tsValue);
                        }
                        continue;
                    }
                }
                //根据该列获得值
                Object columnValue = rs.getObject(i);
                //DB 值为 NULL 时跳过：BeanUtils 默认转换器对 null 的 Integer 等会抛 ConversionException
                if (columnValue != null) {
                    BeanUtils.setProperty(instance, columnLabel, columnValue);
                }
            }
            return instance ;
        } catch (Exception e) {
            log.error("操作异常", e);
            return null ;
        }
    }
}
