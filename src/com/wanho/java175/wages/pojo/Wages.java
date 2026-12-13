package com.wanho.java175.wages.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
public class Wages {

  private int wagesid;
  private String userid;
  private Integer money;
  private Integer overtimepay;
  private Integer bonus;
  private Date paytime;
  private Integer paywages;

  private int payid;
  private String username;
  private String positionname;


}
