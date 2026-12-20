package com.resterant.travel.commen.response;

import lombok.Data;

import java.util.List;

/**
 * 通用分页返回结构
 * 用于帖子信息流等需要分页的接口
 */
@Data
public class PageResult<T> {

    /** 当前页数据 */
    private List<T> list;

    /** 总条数 */
    private long total;

    /** 当前页码（从 1 开始） */
    private int page;

    /** 每页条数 */
    private int size;

    /** 是否还有下一页 */
    private boolean hasMore;

    public PageResult() {
    }

    public PageResult(List<T> list, long total, int page, int size, boolean hasMore) {
        this.list = list;
        this.total = total;
        this.page = page;
        this.size = size;
        this.hasMore = hasMore;
    }
}
