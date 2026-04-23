package com.wordlearning.WordCCB.common;

import java.util.List;

/**
 * 分页结果类
 * 用于统一封装分页数据响应
 */
public class PageResult<T> {
    
    private List<T> list; // 数据列表
    private int total; // 总记录数
    private int pageNum; // 当前页码
    private int pageSize; // 每页大小
    
    // 计算总页数
    public int getPages() {
        return total % pageSize == 0 ? total / pageSize : total / pageSize + 1;
    }
    
    // Getter and Setter methods
    public List<T> getList() {
        return list;
    }
    
    public void setList(List<T> list) {
        this.list = list;
    }
    
    public int getTotal() {
        return total;
    }
    
    public void setTotal(int total) {
        this.total = total;
    }
    
    public int getPageNum() {
        return pageNum;
    }
    
    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }
    
    public int getPageSize() {
        return pageSize;
    }
    
    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
}