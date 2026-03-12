package com.example.library.service;

import com.example.library.dto.BookItemDTO;
import com.example.library.dto.BorrowRecordItemDTO;
import com.example.library.dto.GetBooksDataDTO;
import com.example.library.dto.GetBooksResponseDTO;
import com.example.library.dto.PatchBorrowRecordsDataDTO;
import com.example.library.dto.PatchBorrowRecordsResponseDTO;
import com.example.library.dto.PostBooksDataDTO;
import com.example.library.dto.PostBooksRequestDTO;
import com.example.library.dto.PostBooksResponseDTO;
import com.example.library.dto.PostBorrowRecordsDataDTO;
import com.example.library.dto.PostBorrowRecordsRequestDTO;
import com.example.library.dto.PostBorrowRecordsResponseDTO;
import com.example.library.exception.BusinessException;
import com.example.library.model.Book;
import com.example.library.model.BorrowRecord;
import com.example.library.model.BorrowRecordStatusEnum;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class LibraryService {

    private static final String SUCCESS_CODE = "00000";
    private static final String VALIDATION_ERROR_CODE = "A0001";
    private static final String NO_STOCK_ERROR_CODE = "A0002";
    private static final String BOOK_NOT_FOUND_ERROR_CODE = "A0003";
    private static final String RECORD_NOT_FOUND_ERROR_CODE = "A0004";

    private final Map<String, Book> booksById = new LinkedHashMap<>();
    private final Map<String, BorrowRecord> recordsById = new LinkedHashMap<>();
    private final AtomicLong bookSequence = new AtomicLong(1L);
    private final AtomicLong recordSequence = new AtomicLong(1L);

    public synchronized GetBooksResponseDTO listBooks() {
        List<BookItemDTO> bookItems = booksById.values().stream()
            .sorted(Comparator.comparing(Book::getCreatedAt))
            .map(this::toBookItemDTO)
            .toList();

        return new GetBooksResponseDTO(SUCCESS_CODE, "館藏查詢成功。", new GetBooksDataDTO(bookItems));
    }

    public synchronized PostBooksResponseDTO createBook(PostBooksRequestDTO requestDTO) {
        validateCreateBookRequest(requestDTO);

        String bookId = formatBookId(bookSequence.getAndIncrement());
        Instant now = Instant.now();

        Book book = new Book();
        book.setBookId(bookId);
        book.setTitle(requestDTO.getTitle().trim());
        book.setAuthor(requestDTO.getAuthor().trim());
        book.setTotalCopies(requestDTO.getTotalCopies());
        book.setAvailableCopies(requestDTO.getTotalCopies());
        book.setCreatedAt(now);
        book.setUpdatedAt(now);

        booksById.put(bookId, book);

        return new PostBooksResponseDTO(
            SUCCESS_CODE,
            "書籍新增成功。",
            new PostBooksDataDTO(toBookItemDTO(book))
        );
    }

    public synchronized PostBorrowRecordsResponseDTO borrowBook(
        String bookId,
        PostBorrowRecordsRequestDTO requestDTO
    ) {
        validateBorrowRequest(requestDTO);

        Book book = booksById.get(bookId);
        if (book == null) {
            throw new BusinessException(BOOK_NOT_FOUND_ERROR_CODE, "找不到指定書籍。");
        }

        if (book.getAvailableCopies() <= 0) {
            throw new BusinessException(NO_STOCK_ERROR_CODE, "此書已無可借庫存。");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        book.setUpdatedAt(Instant.now());

        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setRecordId(formatBorrowRecordId(recordSequence.getAndIncrement()));
        borrowRecord.setBookId(book.getBookId());
        borrowRecord.setBorrowerName(requestDTO.getBorrowerName().trim());
        borrowRecord.setStatus(BorrowRecordStatusEnum.BORROWED);
        borrowRecord.setBorrowedAt(Instant.now());
        recordsById.put(borrowRecord.getRecordId(), borrowRecord);

        return new PostBorrowRecordsResponseDTO(
            SUCCESS_CODE,
            "借出成功。",
            new PostBorrowRecordsDataDTO(toBookItemDTO(book), toBorrowRecordItemDTO(borrowRecord))
        );
    }

    public synchronized PatchBorrowRecordsResponseDTO returnBook(String recordId) {
        BorrowRecord borrowRecord = recordsById.get(recordId);
        if (borrowRecord == null || borrowRecord.getStatus() != BorrowRecordStatusEnum.BORROWED) {
            throw new BusinessException(RECORD_NOT_FOUND_ERROR_CODE, "找不到未歸還借閱紀錄。");
        }

        Book book = booksById.get(borrowRecord.getBookId());
        if (book == null) {
            throw new BusinessException(BOOK_NOT_FOUND_ERROR_CODE, "找不到指定書籍。");
        }

        borrowRecord.setStatus(BorrowRecordStatusEnum.RETURNED);
        borrowRecord.setReturnedAt(Instant.now());

        book.setAvailableCopies(Math.min(book.getTotalCopies(), book.getAvailableCopies() + 1));
        book.setUpdatedAt(Instant.now());

        return new PatchBorrowRecordsResponseDTO(
            SUCCESS_CODE,
            "歸還成功。",
            new PatchBorrowRecordsDataDTO(toBookItemDTO(book), toBorrowRecordItemDTO(borrowRecord))
        );
    }

    public synchronized void clearAll() {
        booksById.clear();
        recordsById.clear();
        bookSequence.set(1L);
        recordSequence.set(1L);
    }

    private void validateCreateBookRequest(PostBooksRequestDTO requestDTO) {
        if (requestDTO == null
            || !StringUtils.hasText(requestDTO.getTitle())
            || !StringUtils.hasText(requestDTO.getAuthor())
            || requestDTO.getTotalCopies() < 1) {
            throw new BusinessException(VALIDATION_ERROR_CODE, "書名、作者與庫存數量皆為必填，且庫存需大於 0。");
        }
    }

    private void validateBorrowRequest(PostBorrowRecordsRequestDTO requestDTO) {
        if (requestDTO == null || !StringUtils.hasText(requestDTO.getBorrowerName())) {
            throw new BusinessException(VALIDATION_ERROR_CODE, "借閱人姓名為必填。");
        }
    }

    private BookItemDTO toBookItemDTO(Book book) {
        BookItemDTO itemDTO = new BookItemDTO();
        itemDTO.setBookId(book.getBookId());
        itemDTO.setTitle(book.getTitle());
        itemDTO.setAuthor(book.getAuthor());
        itemDTO.setTotalCopies(book.getTotalCopies());
        itemDTO.setAvailableCopies(book.getAvailableCopies());

        BorrowRecord activeBorrowRecord = findLatestActiveBorrowRecord(book.getBookId());
        itemDTO.setStatus(activeBorrowRecord == null ? "AVAILABLE" : "BORROWED");
        itemDTO.setBorrowerName(activeBorrowRecord == null ? null : activeBorrowRecord.getBorrowerName());
        itemDTO.setActiveBorrowRecordId(activeBorrowRecord == null ? null : activeBorrowRecord.getRecordId());
        return itemDTO;
    }

    private BorrowRecordItemDTO toBorrowRecordItemDTO(BorrowRecord borrowRecord) {
        BorrowRecordItemDTO itemDTO = new BorrowRecordItemDTO();
        itemDTO.setRecordId(borrowRecord.getRecordId());
        itemDTO.setBookId(borrowRecord.getBookId());
        itemDTO.setBorrowerName(borrowRecord.getBorrowerName());
        itemDTO.setStatus(borrowRecord.getStatus().name());
        return itemDTO;
    }

    private BorrowRecord findLatestActiveBorrowRecord(String bookId) {
        List<BorrowRecord> matchingRecords = new ArrayList<>();
        for (BorrowRecord borrowRecord : recordsById.values()) {
            if (borrowRecord.getBookId().equals(bookId)
                && borrowRecord.getStatus() == BorrowRecordStatusEnum.BORROWED) {
                matchingRecords.add(borrowRecord);
            }
        }

        return matchingRecords.stream()
            .max(Comparator.comparing(BorrowRecord::getBorrowedAt))
            .orElse(null);
    }

    private String formatBookId(long sequenceNumber) {
        return "BOOK-" + String.format("%03d", sequenceNumber);
    }

    private String formatBorrowRecordId(long sequenceNumber) {
        return "BR-" + String.format("%03d", sequenceNumber);
    }
}
