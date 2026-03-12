package com.example.library.controller;

import com.example.library.dto.GetBooksResponseDTO;
import com.example.library.dto.PostBooksRequestDTO;
import com.example.library.dto.PostBooksResponseDTO;
import com.example.library.service.LibraryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final LibraryService libraryService;

    public BookController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping
    public GetBooksResponseDTO listBooks() {
        return libraryService.listBooks();
    }

    @PostMapping
    public PostBooksResponseDTO createBook(@RequestBody PostBooksRequestDTO requestDTO) {
        return libraryService.createBook(requestDTO);
    }
}
