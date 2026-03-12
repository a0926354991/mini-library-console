package com.example.library.dto;

public class PostBooksDataDTO {

    private BookItemDTO book;

    public PostBooksDataDTO() {
    }

    public PostBooksDataDTO(BookItemDTO book) {
        this.book = book;
    }

    public BookItemDTO getBook() {
        return book;
    }

    public void setBook(BookItemDTO book) {
        this.book = book;
    }
}
