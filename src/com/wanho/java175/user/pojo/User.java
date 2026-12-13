package com.wanho.java175.user.pojo;

import com.wanho.java175.department.pojo.Department;



import lombok.Data;

import java.sql.Date;

@Data
public class User {

  private String userid;
  private String username;
  private String departmentid;
  private String positionid;
  private String sex;
  private Date createtime;
  private String email;
  private String phone;
  private String del;
  private String introduce;

  private String departmentname;

  private String positionname;

  private String pic;

  private Integer money;


}
