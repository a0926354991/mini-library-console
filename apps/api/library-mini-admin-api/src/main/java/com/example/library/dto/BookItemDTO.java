package com.example.library.dto;

public class BookItemDTO {

    private String bookId;
    private String title;
    private String author;
    private int totalCopies;
    private int availableCopies;
    private String status;
    private String borrowerName;
    private String activeBorrowRecordId;

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public void setBorrowerName(String borrowerName) {
        this.borrowerName = borrowerName;
    }

    public String getActiveBorrowRecordId() {
        return activeBorrowRecordId;
    }

    public void setActiveBorrowRecordId(String activeBorrowRecordId) {
        this.activeBorrowRecordId = activeBorrowRecordId;
    }
}
