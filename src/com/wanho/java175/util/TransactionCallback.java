package com.wanho.java175.util;

@FunctionalInterface
public interface TransactionCallback<T> {
    T execute() throws Exception;
}
