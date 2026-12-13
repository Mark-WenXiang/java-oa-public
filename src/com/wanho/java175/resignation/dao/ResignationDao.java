package com.wanho.java175.resignation.dao;


import com.wanho.java175.resignation.pojo.Resignation;
import com.wanho.java175.resignation.vo.ResignationVo;

import java.util.List;

public interface ResignationDao {

    boolean insert(Resignation resignation) ;

    List<Resignation> insert();
    ResignationVo selectById(String id) ;
}
