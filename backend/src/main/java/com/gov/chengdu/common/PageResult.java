package com.gov.chengdu.common;

import lombok.Data;
import java.util.List;

@Data
public class PageResult<T> {
    private long total;
    private long page;
    private long pageSize;
    private List<T> records;

    public static <T> PageResult<T> of(long total, List<T> records) {
        PageResult<T> result = new PageResult<>();
        result.setTotal(total);
        result.setRecords(records);
        return result;
    }

    public PageResult<T> page(long page, long pageSize) {
        this.page = page;
        this.pageSize = pageSize;
        return this;
    }
}
