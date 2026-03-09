package com.example.library.dto;

import com.example.library.domain.BookStatusEnum;
import lombok.Data;

@Data
public class PostBooksDataDTO {

    private Long bookId;
    private String title;
    private String author;
    private Integer totalQuantity;
    private Integer availableQuantity;
    private BookStatusEnum status;
    private String createdAt;
}
