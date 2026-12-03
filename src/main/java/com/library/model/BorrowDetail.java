package com.library.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Bang borrow_details. status: BORROWED / RETURNED / LOST / DAMAGED / OVERDUE. */
public class BorrowDetail {
    private int id;
    private int borrowRequestId;
    private int bookCopyId;
    private String status;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private int renewedCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public BorrowDetail() {
    }

    public BorrowDetail(int id, int borrowRequestId, int bookCopyId, String status, LocalDate dueDate,
                        LocalDate returnDate, int renewedCount,
                        LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.borrowRequestId = borrowRequestId;
        this.bookCopyId = bookCopyId;
        this.status = status;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.renewedCount = renewedCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getBorrowRequestId() { return borrowRequestId; }
    public void setBorrowRequestId(int borrowRequestId) { this.borrowRequestId = borrowRequestId; }
    public int getBookCopyId() { return bookCopyId; }
    public void setBookCopyId(int bookCopyId) { this.bookCopyId = bookCopyId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public int getRenewedCount() { return renewedCount; }
    public void setRenewedCount(int renewedCount) { this.renewedCount = renewedCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
