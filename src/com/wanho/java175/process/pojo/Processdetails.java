package com.wanho.java175.process.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder@NoArgsConstructor@AllArgsConstructor@Data
public class Processdetails {


  private long id;
  private String setid;
  private long processid;
  private java.sql.Date createtime;
  private java.sql.Date starttime;
  private java.sql.Date endtime;
  private java.sql.Date updatetime;
  private String states;
  private String title;
  private String cont;



}
