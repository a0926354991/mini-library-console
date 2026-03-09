package com.example.library.domain;

import lombok.Data;

@Data
public class BookEntity {

    private Long id;
    private String title;
    private String author;
    private Integer totalQuantity;
    private Integer availableQuantity;
    private BookStatusEnum status;
    private String createdAt;
    private String updatedAt;
}
