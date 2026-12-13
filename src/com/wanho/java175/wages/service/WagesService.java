package com.wanho.java175.wages.service;

import com.wanho.java175.user.pojo.Position;
import com.wanho.java175.wages.pojo.Wages;

import java.util.List;

public interface WagesService {
    List<Wages> selectAll();



    List<Wages> selectNoPay();

    List<Wages> selectAllPay();

    List<Wages> selectById(String loginUserid);

    boolean insertPay(String userid);

    List<Wages> selectMoney(String userid);

    boolean updateWages(Wages wages);
}
