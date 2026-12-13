package com.wanho.java175.propose.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class Propose {

  private long proposeid;
  private String setuserid;
  private String getuserid;
  private String title;
  private String cont;
  private String states;
  private Date createtime;

 private  String userid;
private String username;
private String positionname;
private String departmentname;


}
