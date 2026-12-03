package com.library.dao;

import com.library.dto.BookDto;
import com.library.exception.AppException;
import com.library.model.Book;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** DAO tong hop so lieu dashboard (chi SELECT thong ke). */
public class DashboardDao extends BaseDao {

    private long count(String sql) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0;
        } catch (SQLException e) {
            throw new AppException("Loi thong ke dashboard: " + e.getMessage(), e);
        }
    }

    private long count(String sql, int param) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        } catch (SQLException e) {
            throw new AppException("Loi thong ke dashboard: " + e.getMessage(), e);
        }
    }

    private BigDecimal sum(String sql) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                BigDecimal v = rs.getBigDecimal(1);
                return v == null ? BigDecimal.ZERO : v;
            }
            return BigDecimal.ZERO;
        } catch (SQLException e) {
            throw new AppException("Loi thong ke dashboard: " + e.getMessage(), e);
        }
    }

    private BigDecimal sum(String sql, int param) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal v = rs.getBigDecimal(1);
                    return v == null ? BigDecimal.ZERO : v;
                }
                return BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            throw new AppException("Loi thong ke dashboard: " + e.getMessage(), e);
        }
    }

    public long countBooks() {
        return count("SELECT COUNT(*) FROM books WHERE deleted_at IS NULL");
    }

    public long countCopies() {
        return count("SELECT COALESCE(SUM(total_copies), 0) FROM books WHERE deleted_at IS NULL");
    }

    public long countReaders() {
        return count("SELECT COUNT(*) FROM readers WHERE deleted_at IS NULL");
    }

    public long countEmployees() {
        return count("SELECT COUNT(*) FROM employees WHERE deleted_at IS NULL");
    }

    public long countBorrowedCopies() {
        return count("SELECT COUNT(*) FROM book_copies WHERE status = 'BORROWED' AND deleted_at IS NULL");
    }

    public long countAvailableCopies() {
        return count("SELECT COALESCE(SUM(available_copies), 0) FROM books WHERE deleted_at IS NULL");
    }

    /** So chi tiet dang muon nhung da qua han tra. */
    public long countOverdue() {
        return count("SELECT COUNT(*) FROM borrow_details d JOIN borrow_requests r ON r.id = d.borrow_request_id "
                + "WHERE d.status = 'BORROWED' AND d.due_date < CURDATE() AND r.status IN ('BORROWED', 'PARTIAL_RETURNED', 'OVERDUE')");
    }

    public BigDecimal totalUnpaidFines() {
        return sum("SELECT COALESCE(SUM(amount - paid_amount), 0) FROM fines WHERE status IN ('UNPAID', 'PARTIAL')");
    }

    public long countTodayBorrows() {
        return count("SELECT COUNT(*) FROM borrow_requests WHERE DATE(borrow_date) = CURDATE() AND status IN ('BORROWED', 'RETURNED', 'PARTIAL_RETURNED')");
    }

    public long countTodayReturns() {
        return count("SELECT COUNT(*) FROM return_records WHERE DATE(return_date) = CURDATE()");
    }

    public long countPendingRequests() {
        return count("SELECT COUNT(*) FROM borrow_requests WHERE status = 'PENDING'");
    }

    public long countMyBorrowed(int readerId) {
        return count("SELECT COUNT(*) FROM borrow_details d JOIN borrow_requests r ON r.id = d.borrow_request_id "
                + "WHERE r.reader_id = ? AND d.status = 'BORROWED' AND r.status IN ('BORROWED', 'PARTIAL_RETURNED', 'OVERDUE')", readerId);
    }

    public long countMyOverdue(int readerId) {
        return count("SELECT COUNT(*) FROM borrow_details d JOIN borrow_requests r ON r.id = d.borrow_request_id "
                + "WHERE r.reader_id = ? AND d.status = 'BORROWED' AND d.due_date < CURDATE() AND r.status IN ('BORROWED', 'PARTIAL_RETURNED', 'OVERDUE')", readerId);
    }

    public BigDecimal myUnpaidFines(int readerId) {
        return sum("SELECT COALESCE(SUM(amount - paid_amount), 0) FROM fines "
                + "WHERE reader_id = ? AND status IN ('UNPAID', 'PARTIAL')", readerId);
    }

    /** Luot muon theo thang: [{month: "2026-11", count: 12}, ...] moi nhat truoc. */
    public List<Map<String, Object>> borrowByMonth(int months) {
        int safeMonths = months <= 0 ? 6 : months;
        String sql = "SELECT DATE_FORMAT(request_date, '%Y-%m') AS month, COUNT(*) AS count "
                + "FROM borrow_requests WHERE request_date >= DATE_SUB(CURDATE(), INTERVAL ? MONTH) "
                + "GROUP BY DATE_FORMAT(request_date, '%Y-%m') ORDER BY month DESC";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, safeMonths);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("month", rs.getString("month"));
                    row.put("count", rs.getLong("count"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi thong ke muon theo thang: " + e.getMessage(), e);
        }
        return list;
    }

    /** Top sach duoc muon nhieu nhat. */
    public List<BookDto> topBorrowedBooks(int limit) {
        int safeLimit = limit <= 0 ? 5 : limit;
        String sql = "SELECT b.*, COUNT(d.id) AS borrow_count FROM books b "
                + "JOIN book_copies c ON c.book_id = b.id "
                + "JOIN borrow_details d ON d.book_copy_id = c.id "
                + "WHERE b.deleted_at IS NULL GROUP BY b.id ORDER BY borrow_count DESC LIMIT ?";
        List<BookDto> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, safeLimit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Book book = BookDao.mapBook(rs);
                    BookDto dto = new BookDto();
                    dto.setBook(book);
                    dto.setAuthorNames(new ArrayList<>());
                    dto.setAvailableCopies(book.getAvailableCopies());
                    list.add(dto);
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay top sach muon: " + e.getMessage(), e);
        }
        return list;
    }
}
