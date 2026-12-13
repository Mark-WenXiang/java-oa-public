package com.wanho.java175.util;

import lombok.extern.slf4j.Slf4j;
import java.text.SimpleDateFormat;

/**
 * @author: 杨光
 */
@Slf4j
public class StrToSqlDate {

    /**
     *@param返回java.sql.Date格式的**/
    public java.sql.Date strToDate(String strDate){
        String str = strDate;
        SimpleDateFormat format = new SimpleDateFormat("yyyy/MM/dd");
        java.util.Date d = null;
        try {
            d = format.parse(str);
        } catch (Exception e) {
            log.error("操作异常", e);
        }
        java.sql.Date date = new java.sql.Date(d.getTime());
        return date;
    }

           /**
            *@param返回java.sql.Time格式的**/
    public java.sql.Time strToTime(String strDate) {
        String str = strDate;
        SimpleDateFormat format = new SimpleDateFormat("hh:mm:ss");
        java.util.Date d = null;
        try {
            d = format.parse(str);
        } catch (Exception e) {
            log.error("操作异常", e);
        }
        java.sql.Time date = new java.sql.Time(d.getTime());
        return date;
    }




}
