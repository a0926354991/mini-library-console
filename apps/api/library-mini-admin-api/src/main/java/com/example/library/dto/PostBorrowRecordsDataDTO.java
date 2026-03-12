package com.example.library.dto;

public class PostBorrowRecordsDataDTO {

    private BookItemDTO book;
    private BorrowRecordItemDTO borrowRecord;

    public PostBorrowRecordsDataDTO() {
    }

    public PostBorrowRecordsDataDTO(BookItemDTO book, BorrowRecordItemDTO borrowRecord) {
        this.book = book;
        this.borrowRecord = borrowRecord;
    }

    public BookItemDTO getBook() {
        return book;
    }

    public void setBook(BookItemDTO book) {
        this.book = book;
    }

    public BorrowRecordItemDTO getBorrowRecord() {
        return borrowRecord;
    }

    public void setBorrowRecord(BorrowRecordItemDTO borrowRecord) {
        this.borrowRecord = borrowRecord;
    }
}
