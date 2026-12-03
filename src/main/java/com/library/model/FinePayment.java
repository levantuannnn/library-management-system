package com.library.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Bang fine_payments. */
public class FinePayment {
    private int id;
    private int fineId;
    private BigDecimal amount;
    private String paymentMethod; // CASH / TRANSFER / ...
    private Integer paidBy;
    private LocalDateTime paymentDate;
    private String note;
    private LocalDateTime createdAt;

    public FinePayment() {
    }

    public FinePayment(int id, int fineId, BigDecimal amount, String paymentMethod, Integer paidBy,
                       LocalDateTime paymentDate, String note, LocalDateTime createdAt) {
        this.id = id;
        this.fineId = fineId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paidBy = paidBy;
        this.paymentDate = paymentDate;
        this.note = note;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getFineId() { return fineId; }
    public void setFineId(int fineId) { this.fineId = fineId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public Integer getPaidBy() { return paidBy; }
    public void setPaidBy(Integer paidBy) { this.paidBy = paidBy; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
