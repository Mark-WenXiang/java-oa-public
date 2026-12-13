package com.wanho.java175.email.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Email {

  private long emailid;
  private String setmail;
  private String getemail;
  private String title;
  private String cont;
  private java.sql.Date createday;
  private java.sql.Time createtime;
  private String states;


  private int noRead;

}
