package com.wanho.java175.processdetails.pojo;

import lombok.Data;

import java.sql.Date;

@Data
public class ProcessAudit {

    private int id;
    private String setid;
    private int processid;
    private Date createtime;
    private Date starttime;
    private Date endtime;
    private Date updatetime;
    private String states;
    private String title;
    private String cont;

}
