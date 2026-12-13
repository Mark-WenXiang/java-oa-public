package com.wanho.java175.customer.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class Customer {
    private int customerid;
    private String customercompany;
    private String customername;
    private String customerphone;
    private String customeremail;
    private String customercity;
    private String customerintroduct;
    private String customerface;
    private String customerdel;
    private String customernote;

    //获取客户数量
    private Integer customercount;

}
