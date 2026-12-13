package com.wanho.java175.schedule.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class Schedule {

  private long scheduleid;
  private String userid;
  private String title;
  private String cont;
  private java.sql.Date day;
  private java.sql.Time time;


}
