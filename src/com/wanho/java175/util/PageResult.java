package com.wanho.java175.util;

import java.util.Collections;
import java.util.List;

/**
 * 通用分页结果，配合 {@link JDBCTemplate#queryPage} 使用。
 */
public class PageResult<T> {
    private final int pageNo;
    private final int pageSize;
    private final int total;
    private final List<T> list;

    public PageResult(int pageNo, int pageSize, int total, List<T> list) {
        this.pageSize = pageSize < 1 ? 10 : pageSize;
        this.total = Math.max(total, 0);
        int totalPages = getTotalPages();
        this.pageNo = Math.min(Math.max(pageNo, 1), Math.max(totalPages, 1));
        this.list = list == null ? Collections.<T>emptyList() : list;
    }

    public int getPageNo() {
        return pageNo;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getTotal() {
        return total;
    }

    public List<T> getList() {
        return list;
    }

    public int getTotalPages() {
        return total == 0 ? 0 : (total + pageSize - 1) / pageSize;
    }

    public int getOffset() {
        return (pageNo - 1) * pageSize;
    }

    public boolean isHasPrev() {
        return pageNo > 1;
    }

    public boolean isHasNext() {
        return pageNo < getTotalPages();
    }
}
