package com.example.library.dto;

import com.example.library.domain.LoanStatusEnum;
import lombok.Data;

@Data
public class PatchLoansDataDTO {

    private Long loanId;
    private LoanStatusEnum loanStatus;
    private String returnedAt;
}
