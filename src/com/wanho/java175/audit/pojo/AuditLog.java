package com.wanho.java175.audit.pojo;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class AuditLog {
    private Long id;
    private String userid;
    private String method;
    private String uri;
    private Integer status;
    private Integer durationMs;
    private String ip;
    private String userAgent;
    private Timestamp createdAt;
}
