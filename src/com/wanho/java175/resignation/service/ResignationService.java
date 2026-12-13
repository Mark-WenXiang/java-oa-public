package com.wanho.java175.resignation.service;

import com.wanho.java175.resignation.pojo.Resignation;
import com.wanho.java175.resignation.vo.ResignationVo;

import java.util.List;

public interface ResignationService {

    boolean insert(ResignationVo resignationVo);


    List<Resignation> insert();
}
