package com.library.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** So lieu dashboard (admin / thu thu / doc gia dung chung DTO, field khong dung = 0). */
public class DashboardStatsDto {
    public long totalBooks;
    public long totalCopies;
    public long totalReaders;
    public long totalEmployees;
    public long borrowedBooks;
    public long availableBooks;
    public long overdueBooks;
    public BigDecimal totalUnpaidFines = BigDecimal.ZERO;
    public long todayBorrows;
    public long todayReturns;
    public long pendingRequests;
    public long myBorrowed;
    public long myOverdue;
    public BigDecimal myUnpaidFines = BigDecimal.ZERO;
    public List<Map<String, Object>> borrowByMonth;
    public List<BookDto> topBooks;

    public DashboardStatsDto() {
    }

    public long getTotalBooks() { return totalBooks; }
    public void setTotalBooks(long v) { totalBooks = v; }
    public long getTotalCopies() { return totalCopies; }
    public void setTotalCopies(long v) { totalCopies = v; }
    public long getTotalReaders() { return totalReaders; }
    public void setTotalReaders(long v) { totalReaders = v; }
    public long getTotalEmployees() { return totalEmployees; }
    public void setTotalEmployees(long v) { totalEmployees = v; }
    public long getBorrowedBooks() { return borrowedBooks; }
    public void setBorrowedBooks(long v) { borrowedBooks = v; }
    public long getAvailableBooks() { return availableBooks; }
    public void setAvailableBooks(long v) { availableBooks = v; }
    public long getOverdueBooks() { return overdueBooks; }
    public void setOverdueBooks(long v) { overdueBooks = v; }
    public BigDecimal getTotalUnpaidFines() { return totalUnpaidFines; }
    public void setTotalUnpaidFines(BigDecimal v) { totalUnpaidFines = v; }
    public long getTodayBorrows() { return todayBorrows; }
    public void setTodayBorrows(long v) { todayBorrows = v; }
    public long getTodayReturns() { return todayReturns; }
    public void setTodayReturns(long v) { todayReturns = v; }
    public long getPendingRequests() { return pendingRequests; }
    public void setPendingRequests(long v) { pendingRequests = v; }
    public long getMyBorrowed() { return myBorrowed; }
    public void setMyBorrowed(long v) { myBorrowed = v; }
    public long getMyOverdue() { return myOverdue; }
    public void setMyOverdue(long v) { myOverdue = v; }
    public BigDecimal getMyUnpaidFines() { return myUnpaidFines; }
    public void setMyUnpaidFines(BigDecimal v) { myUnpaidFines = v; }
    public List<Map<String, Object>> getBorrowByMonth() { return borrowByMonth; }
    public void setBorrowByMonth(List<Map<String, Object>> v) { borrowByMonth = v; }
    public List<BookDto> getTopBooks() { return topBooks; }
    public void setTopBooks(List<BookDto> v) { topBooks = v; }
}
