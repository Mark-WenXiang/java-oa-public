package com.wanho.java175.attendance.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.var;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Attendance {

  private long id;
  private String userid;
  private java.sql.Date ymd;
  private java.sql.Time morning;
  private java.sql.Time afternoon;
  private String states;
  private String statesa;

  private int year;
  private int month;
  private int day;


}
