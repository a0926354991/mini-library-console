package com.example.library.dto;

import lombok.Data;

import java.util.List;

@Data
public class GetBooksListDataDTO {

    private List<GetBooksItemDTO> items;
    private Integer page;
    private Integer pageSize;
    private Long totalItems;
    private Integer totalPages;
}
