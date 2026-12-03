package com.library.service;

import com.library.dao.BookDao;
import com.library.dao.DashboardDao;
import com.library.dto.DashboardStatsDto;

import java.util.List;
import java.util.Map;

/** So lieu dashboard theo vai tro. */
public class DashboardService {

    private final DashboardDao dashboardDao;
    private final BookDao bookDao;

    public DashboardService() {
        this(new DashboardDao(), new BookDao());
    }

    public DashboardService(DashboardDao dashboardDao) {
        this(dashboardDao, new BookDao());
    }

    public DashboardService(DashboardDao dashboardDao, BookDao bookDao) {
        this.dashboardDao = dashboardDao;
        this.bookDao = bookDao;
    }

    public DashboardStatsDto adminStats() {
        DashboardStatsDto dto = new DashboardStatsDto();
        dto.totalBooks = dashboardDao.countBooks();
        dto.totalCopies = dashboardDao.countCopies();
        dto.totalReaders = dashboardDao.countReaders();
        dto.totalEmployees = dashboardDao.countEmployees();
        dto.borrowedBooks = dashboardDao.countBorrowedCopies();
        dto.availableBooks = dashboardDao.countAvailableCopies();
        dto.overdueBooks = dashboardDao.countOverdue();
        dto.totalUnpaidFines = dashboardDao.totalUnpaidFines();
        dto.todayBorrows = dashboardDao.countTodayBorrows();
        dto.todayReturns = dashboardDao.countTodayReturns();
        dto.pendingRequests = dashboardDao.countPendingRequests();
        dto.borrowByMonth = dashboardDao.borrowByMonth(6);
        dto.topBooks = dashboardDao.topBorrowedBooks(5);
        return dto;
    }

    public DashboardStatsDto librarianStats() {
        DashboardStatsDto dto = adminStats();
        dto.totalEmployees = 0; // Thu thu khong can so lieu nhan su
        return dto;
    }

    public DashboardStatsDto readerStats(int readerId) {
        DashboardStatsDto dto = new DashboardStatsDto();
        dto.myBorrowed = dashboardDao.countMyBorrowed(readerId);
        dto.myOverdue = dashboardDao.countMyOverdue(readerId);
        dto.myUnpaidFines = dashboardDao.myUnpaidFines(readerId);
        dto.pendingRequests = dashboardDao.countPendingRequests();
        dto.borrowByMonth = dashboardDao.borrowByMonth(6);
        dto.topBooks = dashboardDao.topBorrowedBooks(5);
        return dto;
    }

    public List<Map<String, Object>> borrowByMonth(int months) {
        return dashboardDao.borrowByMonth(months);
    }

    public List<com.library.dto.BookDto> topBorrowedBooks(int limit) {
        return dashboardDao.topBorrowedBooks(limit);
    }
}
