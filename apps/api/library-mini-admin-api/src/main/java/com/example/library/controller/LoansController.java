package com.example.library.controller;

import com.example.library.common.ApiResponse;
import com.example.library.dto.GetLoansListDataDTO;
import com.example.library.dto.GetLoansRequestDTO;
import com.example.library.dto.PatchLoansDataDTO;
import com.example.library.dto.PostLoansDataDTO;
import com.example.library.dto.PostLoansRequestDTO;
import com.example.library.service.LoanService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loans")
@Validated
public class LoansController {

    private final LoanService loanService;

    public LoansController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    public ApiResponse<PostLoansDataDTO> postLoans(@RequestBody @Valid PostLoansRequestDTO postLoansRequestDTO) {
        PostLoansDataDTO postLoansDataDTO = loanService.createLoan(postLoansRequestDTO);
        return ApiResponse.success(postLoansDataDTO);
    }

    @GetMapping
    public ApiResponse<GetLoansListDataDTO> getLoans(@ModelAttribute @Valid GetLoansRequestDTO getLoansRequestDTO) {
        GetLoansListDataDTO getLoansListDataDTO = loanService.listLoans(getLoansRequestDTO);
        return ApiResponse.success(getLoansListDataDTO);
    }

    @PatchMapping("/{loanId}/return")
    public ApiResponse<PatchLoansDataDTO> patchLoansReturn(@PathVariable @Min(value = 1) Long loanId) {
        PatchLoansDataDTO patchLoansDataDTO = loanService.returnLoan(loanId);
        return ApiResponse.success(patchLoansDataDTO);
    }
}
