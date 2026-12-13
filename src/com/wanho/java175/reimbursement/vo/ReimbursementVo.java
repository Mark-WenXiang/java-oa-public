package com.wanho.java175.reimbursement.vo;

import com.wanho.java175.reimbursement.pojo.Reimbursement;
import lombok.Data;

import java.sql.Date;
@Data
public class ReimbursementVo extends Reimbursement {

    //id
    private String id;

    //申请人setid
    private String setid;

    //具体流程 processid
    private int processid;

    //创建时间createtime
    private Date createtime;
    //开始时间starttime
    private Date starttime;
    //终止时间endtime
    private Date endtime;
    //修改时间updatetime
    private Date updatetime;
    //状态states
    private String states;
    //标题title
    private String title;
    //内容cont
    private String cont;


}
