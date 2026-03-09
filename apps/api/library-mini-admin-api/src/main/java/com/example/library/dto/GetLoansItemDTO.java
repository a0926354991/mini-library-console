package com.example.library.dto;

import com.example.library.domain.LoanStatusEnum;
import lombok.Data;

@Data
public class GetLoansItemDTO {

    private Long loanId;
    private Long bookId;
    private String bookTitle;
    private String borrowerName;
    private LoanStatusEnum loanStatus;
    private String borrowedAt;
    private String returnedAt;
}
