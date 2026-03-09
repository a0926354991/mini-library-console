package com.example.library.dto;

import lombok.Data;

import java.util.List;

@Data
public class GetLoansListDataDTO {

    private List<GetLoansItemDTO> items;
    private Integer page;
    private Integer pageSize;
    private Long totalItems;
    private Integer totalPages;
}
