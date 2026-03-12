package com.example.library.model;

import java.time.Instant;

public class BorrowRecord {

    private String recordId;
    private String bookId;
    private String borrowerName;
    private BorrowRecordStatusEnum status;
    private Instant borrowedAt;
    private Instant returnedAt;

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public void setBorrowerName(String borrowerName) {
        this.borrowerName = borrowerName;
    }

    public BorrowRecordStatusEnum getStatus() {
        return status;
    }

    public void setStatus(BorrowRecordStatusEnum status) {
        this.status = status;
    }

    public Instant getBorrowedAt() {
        return borrowedAt;
    }

    public void setBorrowedAt(Instant borrowedAt) {
        this.borrowedAt = borrowedAt;
    }

    public Instant getReturnedAt() {
        return returnedAt;
    }

    public void setReturnedAt(Instant returnedAt) {
        this.returnedAt = returnedAt;
    }
}
