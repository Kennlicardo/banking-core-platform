package com.bank.dto;
import lombok.*;
import java.util.List;
@Data @Builder
public class PagedResponse<T> {
    public List<T> content;
    public int page;
    public int size;
    public long totalElements;
    public int totalPages;
}
