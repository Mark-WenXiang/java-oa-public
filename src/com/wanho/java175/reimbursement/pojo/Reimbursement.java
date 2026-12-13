package com.wanho.java175.reimbursement.pojo;


import lombok.Data;

import java.sql.Date;

@Data
public class Reimbursement {
    private String id;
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
