package com.wanho.java175.department.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Department {

    private String departmentid;
    private String name;
    private String introduce;

    private Date createtime;
    private Date updatetime;
    private String del;
    private String informationdepartment;

    //表中无此数据，查询时单独使用
    private String userid;
    private String username;
}
