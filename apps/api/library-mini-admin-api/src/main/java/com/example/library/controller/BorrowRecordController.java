package com.example.library.controller;

import com.example.library.dto.PatchBorrowRecordsResponseDTO;
import com.example.library.dto.PostBorrowRecordsRequestDTO;
import com.example.library.dto.PostBorrowRecordsResponseDTO;
import com.example.library.service.LibraryService;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class BorrowRecordController {

    private final LibraryService libraryService;

    public BorrowRecordController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @PostMapping("/books/{bookId}/borrow-records")
    public PostBorrowRecordsResponseDTO borrowBook(
        @PathVariable String bookId,
        @RequestBody PostBorrowRecordsRequestDTO requestDTO
    ) {
        return libraryService.borrowBook(bookId, requestDTO);
    }

    @PatchMapping("/borrow-records/{recordId}/return")
    public PatchBorrowRecordsResponseDTO returnBook(@PathVariable String recordId) {
        return libraryService.returnBook(recordId);
    }
}
