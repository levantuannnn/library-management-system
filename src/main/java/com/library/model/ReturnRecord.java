package com.library.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Bang return_records. conditionOnReturn: GOOD / DAMAGED / LOST. */
public class ReturnRecord {
    private int id;
    private int borrowDetailId;
    private Integer returnedBy;
    private LocalDateTime returnDate;
    private String conditionOnReturn;
    private int lateDays;
    private BigDecimal fineAmount;
    private String notes;
    private LocalDateTime createdAt;

    public ReturnRecord() {
    }

    public ReturnRecord(int id, int borrowDetailId, Integer returnedBy, LocalDateTime returnDate,
                        String conditionOnReturn, int lateDays, BigDecimal fineAmount, String notes,
                        LocalDateTime createdAt) {
        this.id = id;
        this.borrowDetailId = borrowDetailId;
        this.returnedBy = returnedBy;
        this.returnDate = returnDate;
        this.conditionOnReturn = conditionOnReturn;
        this.lateDays = lateDays;
        this.fineAmount = fineAmount;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getBorrowDetailId() { return borrowDetailId; }
    public void setBorrowDetailId(int borrowDetailId) { this.borrowDetailId = borrowDetailId; }
    public Integer getReturnedBy() { return returnedBy; }
    public void setReturnedBy(Integer returnedBy) { this.returnedBy = returnedBy; }
    public LocalDateTime getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDateTime returnDate) { this.returnDate = returnDate; }
    public String getConditionOnReturn() { return conditionOnReturn; }
    public void setConditionOnReturn(String conditionOnReturn) { this.conditionOnReturn = conditionOnReturn; }
    public int getLateDays() { return lateDays; }
    public void setLateDays(int lateDays) { this.lateDays = lateDays; }
    public BigDecimal getFineAmount() { return fineAmount; }
    public void setFineAmount(BigDecimal fineAmount) { this.fineAmount = fineAmount; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
