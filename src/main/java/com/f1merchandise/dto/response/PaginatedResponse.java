package com.f1merchandise.dto.response;

import java.util.List;

/**
 * Generic paginated response wrapper for list endpoints.
 * Provides pagination metadata alongside the actual content.
 *
 * @param <T> the type of content items
 */
public class PaginatedResponse<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

    /**
     * Default constructor.
     */
    public PaginatedResponse() {
    }

    /**
     * Constructor with all fields.
     *
     * @param content       the list of items for the current page
     * @param page          the current page number (0-indexed)
     * @param size          the page size
     * @param totalElements the total number of elements across all pages
     */
    public PaginatedResponse(List<T> content, int page, int size, long totalElements) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 0;
    }

    /**
     * Gets the content list.
     *
     * @return the list of items
     */
    public List<T> getContent() {
        return content;
    }

    /**
     * Sets the content list.
     *
     * @param content the list of items
     */
    public void setContent(List<T> content) {
        this.content = content;
    }

    /**
     * Gets the current page number.
     *
     * @return the page number (0-indexed)
     */
    public int getPage() {
        return page;
    }

    /**
     * Sets the current page number.
     *
     * @param page the page number
     */
    public void setPage(int page) {
        this.page = page;
    }

    /**
     * Gets the page size.
     *
     * @return the page size
     */
    public int getSize() {
        return size;
    }

    /**
     * Sets the page size.
     *
     * @param size the page size
     */
    public void setSize(int size) {
        this.size = size;
    }

    /**
     * Gets the total number of elements.
     *
     * @return the total elements count
     */
    public long getTotalElements() {
        return totalElements;
    }

    /**
     * Sets the total number of elements.
     *
     * @param totalElements the total elements count
     */
    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    /**
     * Gets the total number of pages.
     *
     * @return the total pages count
     */
    public int getTotalPages() {
        return totalPages;
    }

    /**
     * Sets the total number of pages.
     *
     * @param totalPages the total pages count
     */
    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }
}
