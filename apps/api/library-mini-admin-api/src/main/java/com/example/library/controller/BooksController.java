package com.example.library.controller;

import com.example.library.common.ApiResponse;
import com.example.library.dto.GetBooksListDataDTO;
import com.example.library.dto.GetBooksRequestDTO;
import com.example.library.dto.PostBooksDataDTO;
import com.example.library.dto.PostBooksRequestDTO;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
@Validated
public class BooksController {

    private final BookService bookService;

    public BooksController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping
    public ApiResponse<PostBooksDataDTO> postBooks(@RequestBody @Valid PostBooksRequestDTO postBooksRequestDTO) {
        PostBooksDataDTO postBooksDataDTO = bookService.createBook(postBooksRequestDTO);
        return ApiResponse.success(postBooksDataDTO);
    }

    @GetMapping
    public ApiResponse<GetBooksListDataDTO> getBooks(@ModelAttribute @Valid GetBooksRequestDTO getBooksRequestDTO) {
        GetBooksListDataDTO getBooksListDataDTO = bookService.listBooks(getBooksRequestDTO);
        return ApiResponse.success(getBooksListDataDTO);
    }
}
