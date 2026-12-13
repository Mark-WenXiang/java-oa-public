package com.wanho.java175.processdetails.vo;

import com.wanho.java175.processdetails.pojo.ProApply;
import com.wanho.java175.processdetails.pojo.ProcessAudit;
import com.wanho.java175.processdetails.service.ProcessAuditService;
import lombok.Data;
import org.springframework.beans.BeanUtils;
import java.sql.Date;
@Data
public class ProcessAuditVo extends ProcessAudit {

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
