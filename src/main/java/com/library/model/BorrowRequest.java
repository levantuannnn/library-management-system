package com.library.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Bang borrow_requests. status: PENDING / APPROVED / REJECTED / BORROWED / RETURNED / PARTIAL_RETURNED / OVERDUE / CANCELLED. */
public class BorrowRequest {
    private int id;
    private String requestCode;
    private int readerId;
    private Integer librarianId;
    private String status;
    private LocalDateTime requestDate;
    private LocalDateTime approveDate;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<BorrowDetail> details;

    public BorrowRequest() {
    }

    public BorrowRequest(int id, String requestCode, int readerId, Integer librarianId, String status,
                         LocalDateTime requestDate, LocalDateTime approveDate, LocalDate borrowDate,
                         LocalDate dueDate, LocalDate returnDate, String notes,
                         LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.requestCode = requestCode;
        this.readerId = readerId;
        this.librarianId = librarianId;
        this.status = status;
        this.requestDate = requestDate;
        this.approveDate = approveDate;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getRequestCode() { return requestCode; }
    public void setRequestCode(String requestCode) { this.requestCode = requestCode; }
    public int getReaderId() { return readerId; }
    public void setReaderId(int readerId) { this.readerId = readerId; }
    public Integer getLibrarianId() { return librarianId; }
    public void setLibrarianId(Integer librarianId) { this.librarianId = librarianId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }
    public LocalDateTime getApproveDate() { return approveDate; }
    public void setApproveDate(LocalDateTime approveDate) { this.approveDate = approveDate; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public void setBorrowDate(LocalDate borrowDate) { this.borrowDate = borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<BorrowDetail> getDetails() { return details; }
    public void setDetails(List<BorrowDetail> details) { this.details = details; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
