package com.wanho.java175.process.dao;

import com.wanho.java175.process.pojo.Processdetails;

import java.util.List;

public interface ProcessDao {
    List<Processdetails> selectAll();
}
