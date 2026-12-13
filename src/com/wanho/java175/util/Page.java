package com.wanho.java175.util;

import java.util.List;

/**
 * @program: day10-03-JSP-page-search
 * @description:
 * @author: ChaoFei.Zhang
 * @version: 1.0
 * @create: 2022-09-29 10:25
 */
public class Page {
    private int pageNo ;
    private int pageSize ;
    private List list ;
    private int totalRecord ;
    private int totalPage ;
    private boolean hasPrev ;
    private boolean hasNext ;

    public int getPageNo() {
        return pageNo;
    }

    public void setPageNo(int pageNo) {
        this.pageNo = pageNo;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public List getList() {
        return list;
    }

    public void setList(List list) {
        this.list = list;
    }

    public int getTotalRecord() {
        return totalRecord;
    }

    public void setTotalRecord(int totalRecord) {
        this.totalRecord = totalRecord;
    }

    public int getTotalPage() {
        return (this.getTotalRecord()+this.getPageSize()-1)/this.getPageSize();
    }

    public void setTotalPage(int totalPage) {
        this.totalPage = totalPage;
    }

    public boolean isHasPrev() {
        return this.getPageNo()!=1;
    }

    public void setHasPrev(boolean hasPrev) {
        this.hasPrev = hasPrev;
    }

    public boolean isHasNext() {
        return this.getPageNo()!=this.getTotalPage();
    }

    public void setHasNext(boolean hasNext) {
        this.hasNext = hasNext;
    }
}
