package com.library.dto;

import java.util.List;

/** Ket qua phan trang dung chung. */
public class PagedResult<T> {
    private List<T> items;
    private int page;
    private int pageSize;
    private long totalItems;
    private int totalPages;

    public PagedResult() {
    }

    public PagedResult(List<T> items, int page, int pageSize, long totalItems, int totalPages) {
        this.items = items;
        this.page = page;
        this.pageSize = pageSize;
        this.totalItems = totalItems;
        this.totalPages = totalPages;
    }

    /** Helper: tinh totalPages tu totalItems/pageSize. */
    public static <T> PagedResult<T> of(List<T> items, int page, int pageSize, long totalItems) {
        int safeSize = pageSize <= 0 ? 10 : pageSize;
        int totalPages = (int) Math.ceil((double) totalItems / safeSize);
        return new PagedResult<>(items, page, safeSize, totalItems, totalPages);
    }

    public List<T> getItems() { return items; }
    public void setItems(List<T> items) { this.items = items; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public long getTotalItems() { return totalItems; }
    public void setTotalItems(long totalItems) { this.totalItems = totalItems; }
    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
}
