package com.wanho.java175.project.pojo;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class Project {
    private String pid;
    private String pname;
    private String cont;
    private String rate;
    private Integer bonus;
    private Timestamp createtime;
    private Timestamp updatetime;
    private String state;
    private String del;
    private String memberNames;
}
