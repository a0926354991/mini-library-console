package com.example.library.service;

import com.example.library.common.BusinessCodeEnum;
import com.example.library.common.BusinessException;
import com.example.library.common.TimeProvider;
import com.example.library.domain.LoanEntity;
import com.example.library.dto.GetLoansItemDTO;
import com.example.library.dto.GetLoansListDataDTO;
import com.example.library.dto.GetLoansRequestDTO;
import com.example.library.dto.PatchLoansDataDTO;
import com.example.library.dto.PostLoansDataDTO;
import com.example.library.dto.PostLoansRequestDTO;
import com.example.library.repository.BookRepository;
import com.example.library.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;

    public LoanService(LoanRepository loanRepository, BookRepository bookRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional
    public PostLoansDataDTO createLoan(PostLoansRequestDTO postLoansRequestDTO) {
        String borrowerName = postLoansRequestDTO.getBorrowerName().trim();
        if (borrowerName.isEmpty()) {
            throw new BusinessException(BusinessCodeEnum.VALIDATION_ERROR);
        }

        String currentTime = TimeProvider.nowIsoUtc();
        int decrementRowCount = bookRepository.decrementAvailableQuantity(postLoansRequestDTO.getBookId(), currentTime);
        if (decrementRowCount == 0) {
            throw new BusinessException(BusinessCodeEnum.OUT_OF_STOCK);
        }

        LoanEntity loanEntity = loanRepository.createLoan(postLoansRequestDTO.getBookId(), borrowerName,
                currentTime, currentTime);
        PostLoansDataDTO postLoansDataDTO = new PostLoansDataDTO();
        postLoansDataDTO.setLoanId(loanEntity.getId());
        postLoansDataDTO.setBookId(loanEntity.getBookId());
        postLoansDataDTO.setBorrowerName(loanEntity.getBorrowerName());
        postLoansDataDTO.setLoanStatus(loanEntity.getLoanStatus());
        postLoansDataDTO.setBorrowedAt(loanEntity.getBorrowedAt());
        return postLoansDataDTO;
    }

    public GetLoansListDataDTO listLoans(GetLoansRequestDTO getLoansRequestDTO) {
        int page = getLoansRequestDTO.getPage() == null ? 1 : getLoansRequestDTO.getPage();
        int pageSize = getLoansRequestDTO.getPageSize() == null ? 20 : getLoansRequestDTO.getPageSize();

        List<LoanEntity> loanEntities = loanRepository.listLoans(getLoansRequestDTO.getLoanStatus(), page, pageSize);
        long totalItems = loanRepository.countLoans(getLoansRequestDTO.getLoanStatus());
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);

        List<GetLoansItemDTO> items = loanEntities.stream().map(loanEntity -> {
            GetLoansItemDTO getLoansItemDTO = new GetLoansItemDTO();
            getLoansItemDTO.setLoanId(loanEntity.getId());
            getLoansItemDTO.setBookId(loanEntity.getBookId());
            getLoansItemDTO.setBookTitle(loanEntity.getBookTitle());
            getLoansItemDTO.setBorrowerName(loanEntity.getBorrowerName());
            getLoansItemDTO.setLoanStatus(loanEntity.getLoanStatus());
            getLoansItemDTO.setBorrowedAt(loanEntity.getBorrowedAt());
            getLoansItemDTO.setReturnedAt(loanEntity.getReturnedAt());
            return getLoansItemDTO;
        }).toList();

        GetLoansListDataDTO getLoansListDataDTO = new GetLoansListDataDTO();
        getLoansListDataDTO.setItems(items);
        getLoansListDataDTO.setPage(page);
        getLoansListDataDTO.setPageSize(pageSize);
        getLoansListDataDTO.setTotalItems(totalItems);
        getLoansListDataDTO.setTotalPages(totalPages);
        return getLoansListDataDTO;
    }

    @Transactional
    public PatchLoansDataDTO returnLoan(Long loanId) {
        LoanEntity loanEntity = loanRepository.findBorrowedById(loanId)
                .orElseThrow(() -> new BusinessException(BusinessCodeEnum.INVALID_LOAN_STATE));

        String currentTime = TimeProvider.nowIsoUtc();
        int updatedLoanCount = loanRepository.markReturned(loanId, currentTime, currentTime);
        if (updatedLoanCount == 0) {
            throw new BusinessException(BusinessCodeEnum.INVALID_LOAN_STATE);
        }

        int incrementRowCount = bookRepository.incrementAvailableQuantity(loanEntity.getBookId(), currentTime);
        if (incrementRowCount == 0) {
            throw new BusinessException(BusinessCodeEnum.CLIENT_ERROR);
        }

        PatchLoansDataDTO patchLoansDataDTO = new PatchLoansDataDTO();
        patchLoansDataDTO.setLoanId(loanId);
        patchLoansDataDTO.setLoanStatus(com.example.library.domain.LoanStatusEnum.RETURNED);
        patchLoansDataDTO.setReturnedAt(currentTime);
        return patchLoansDataDTO;
    }
}
