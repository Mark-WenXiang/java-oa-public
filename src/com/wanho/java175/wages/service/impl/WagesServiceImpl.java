package com.wanho.java175.wages.service.impl;

import com.wanho.java175.user.pojo.Position;
import com.wanho.java175.wages.dao.WagesDao;
import com.wanho.java175.wages.dao.impl.WagesDaoImpl;
import com.wanho.java175.wages.pojo.Wages;
import com.wanho.java175.wages.service.WagesService;

import java.sql.Date;
import java.util.List;

public class WagesServiceImpl implements WagesService {

    private WagesDao wagesDao = new WagesDaoImpl();

    @Override
    public List<Wages> selectAll() {
      return wagesDao.selectAll();
    }

    @Override
    public List<Wages> selectNoPay() {
        Date time= new java.sql.Date(new java.util.Date().getTime());
        return wagesDao.selectNoPay(time.getYear()+1900,time.getMonth()+1);
    }

    @Override
    public List<Wages> selectAllPay() {
        return wagesDao.selectAllPay();
    }

    @Override
    public List<Wages> selectById(String loginUserid) {
        return wagesDao.selectById(loginUserid);
    }

    @Override
    public boolean insertPay(String userid) {
        List<Wages> wagesList = wagesDao.selectMoney(userid);
        if (wagesList == null || wagesList.isEmpty()) {
            return false;
        }
        int paywages = wagesList.get(0).getMoney()+wagesList.get(0).getOvertimepay()+wagesList.get(0).getBonus();
        Date time= new java.sql.Date(new java.util.Date().getTime());
        return wagesDao.insertPay(userid, paywages,time);
    }

    @Override
    public List<Wages> selectMoney(String userid) {
        return wagesDao.selectMoney(userid);
    }

    @Override
    public boolean updateWages(Wages wages) {
        return wagesDao.updateWages(wages);
    }
}
