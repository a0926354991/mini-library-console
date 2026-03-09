package com.example.library.domain;

import lombok.Data;

@Data
public class LoanEntity {

    private Long id;
    private Long bookId;
    private String bookTitle;
    private String borrowerName;
    private LoanStatusEnum loanStatus;
    private String borrowedAt;
    private String returnedAt;
    private String createdAt;
    private String updatedAt;
}
