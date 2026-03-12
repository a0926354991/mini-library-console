package com.example.library.dto;

import java.util.List;

public class GetBooksDataDTO {

    private List<BookItemDTO> books;

    public GetBooksDataDTO() {
    }

    public GetBooksDataDTO(List<BookItemDTO> books) {
        this.books = books;
    }

    public List<BookItemDTO> getBooks() {
        return books;
    }

    public void setBooks(List<BookItemDTO> books) {
        this.books = books;
    }
}
