package com.ecommerce.userservice.dto;

import java.util.List;

public class ProductPageResponse {

    private List<ProductResponse> content;
    private long totalItems;
    private int totalPages;
    private int currentPage;
    private int size;

    public ProductPageResponse() {
    }

    public ProductPageResponse(List<ProductResponse> content, long totalItems, int totalPages, int currentPage, int size) {
        this.content = content;
        this.totalItems = totalItems;
        this.totalPages = totalPages;
        this.currentPage = currentPage;
        this.size = size;
    }

    public List<ProductResponse> getContent() {
        return content;
    }

    public void setContent(List<ProductResponse> content) {
        this.content = content;
    }

    public long getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(long totalItems) {
        this.totalItems = totalItems;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }
}
