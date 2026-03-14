package com.hotelshare.common;

import lombok.Data;
import java.util.List;

@Data
public class PageResult<T> {
    
    private Long total;
    private Long pages;
    private Long current;
    private Long size;
    private List<T> records;
    
    public PageResult(Long total, Long current, Long size, List<T> records) {
        this.total = total;
        this.current = current;
        this.size = size;
        this.records = records;
        this.pages = (total + size - 1) / size;
    }
    
    public PageResult(List<T> records, Long total, Long current, Long size) {
        this.records = records;
        this.total = total;
        this.current = current;
        this.size = size;
        this.pages = size > 0 ? (total + size - 1) / size : 0L;
    }
}
