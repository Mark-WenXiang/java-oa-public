package com.wanho.java175.util;

/**
 * 业务异常：携带 HTTP 状态码与对用户友好的提示，由统一异常过滤器处理。
 */
public class AppException extends RuntimeException {
    private final int statusCode;

    public AppException(String message) {
        this(500, message);
    }

    public AppException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public AppException(int statusCode, String message, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
