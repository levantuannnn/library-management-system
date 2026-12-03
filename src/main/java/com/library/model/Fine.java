package com.library.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Bang fines. type: OVERDUE / LOST / DAMAGED. status: UNPAID / PARTIAL / PAID. */
public class Fine {
    private int id;
    private int readerId;
    private Integer borrowRequestId;
    private Integer borrowDetailId;
    private String type;
    private BigDecimal amount;
    private BigDecimal paidAmount;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Fine() {
    }

    public Fine(int id, int readerId, Integer borrowRequestId, Integer borrowDetailId, String type,
                BigDecimal amount, BigDecimal paidAmount, String status,
                LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.readerId = readerId;
        this.borrowRequestId = borrowRequestId;
        this.borrowDetailId = borrowDetailId;
        this.type = type;
        this.amount = amount;
        this.paidAmount = paidAmount;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getReaderId() { return readerId; }
    public void setReaderId(int readerId) { this.readerId = readerId; }
    public Integer getBorrowRequestId() { return borrowRequestId; }
    public void setBorrowRequestId(Integer borrowRequestId) { this.borrowRequestId = borrowRequestId; }
    public Integer getBorrowDetailId() { return borrowDetailId; }
    public void setBorrowDetailId(Integer borrowDetailId) { this.borrowDetailId = borrowDetailId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    /** So tien con phai tra = amount - paidAmount. */
    public BigDecimal getRemaining() {
        BigDecimal a = amount == null ? BigDecimal.ZERO : amount;
        BigDecimal p = paidAmount == null ? BigDecimal.ZERO : paidAmount;
        return a.subtract(p);
    }
}
