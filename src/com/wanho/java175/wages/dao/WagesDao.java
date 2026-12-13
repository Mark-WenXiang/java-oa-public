package com.wanho.java175.wages.dao;

import com.wanho.java175.user.pojo.Position;
import com.wanho.java175.wages.pojo.Wages;

import java.sql.Date;
import java.util.List;

public interface WagesDao {
    List<Wages> selectAll();



    List<Wages> selectNoPay(int year, int month);

    List<Wages> selectAllPay();

    List<Wages> selectById(String loginUserid);

    boolean insertPay(String userid, int paywages, Date time);

    List<Wages> selectMoney(String userid);

    boolean updateWages(Wages wages);
}
