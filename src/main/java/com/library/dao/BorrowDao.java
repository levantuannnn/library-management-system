package com.library.dao;

import com.library.dto.PagedResult;
import com.library.exception.AppException;
import com.library.model.BorrowDetail;
import com.library.model.BorrowRequest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO bang borrow_requests + borrow_details. */
public class BorrowDao extends BaseDao {

    private static final String REQ_COLS = "id, request_code, reader_id, librarian_id, status, request_date, "
            + "approve_date, borrow_date, due_date, return_date, notes, created_at, updated_at";
    private static final String DET_COLS = "id, borrow_request_id, book_copy_id, status, due_date, "
            + "return_date, renewed_count, created_at, updated_at";

    // ---------------- BorrowRequest ----------------

    public BorrowRequest findRequestById(int id) {
        String sql = "SELECT " + REQ_COLS + " FROM borrow_requests WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRequest(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim phieu muon: " + e.getMessage(), e);
        }
    }

    public BorrowRequest findRequestById(Connection conn, int id) {
        String sql = "SELECT " + REQ_COLS + " FROM borrow_requests WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRequest(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim phieu muon: " + e.getMessage(), e);
        }
    }

    public BorrowRequest findById(int id) {
        return findRequestById(id);
    }

    public List<BorrowRequest> findAll() {
        String sql = "SELECT " + REQ_COLS + " FROM borrow_requests ORDER BY id DESC";
        List<BorrowRequest> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRequest(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay danh sach phieu muon: " + e.getMessage(), e);
        }
        return list;
    }

    public List<BorrowRequest> findRequestsByReader(int readerId) {
        String sql = "SELECT " + REQ_COLS + " FROM borrow_requests WHERE reader_id = ? ORDER BY id DESC";
        List<BorrowRequest> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, readerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRequest(rs));
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay lich su muon: " + e.getMessage(), e);
        }
        return list;
    }

    public PagedResult<BorrowRequest> searchRequests(String status, Integer readerId, int page, int pageSize) {
        int safePage = Math.max(1, page);
        int safeSize = pageSize <= 0 ? 10 : pageSize;
        int offset = (safePage - 1) * safeSize;
        StringBuilder where = new StringBuilder("WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (status != null && !status.isBlank()) {
            where.append(" AND status = ?");
            params.add(status.trim());
        }
        if (readerId != null) {
            where.append(" AND reader_id = ?");
            params.add(readerId);
        }
        String countSql = "SELECT COUNT(*) FROM borrow_requests " + where;
        String sql = "SELECT " + REQ_COLS + " FROM borrow_requests " + where + " ORDER BY id DESC LIMIT ? OFFSET ?";
        long total = 0;
        List<BorrowRequest> items = new ArrayList<>();
        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(countSql)) {
                bindParams(ps, params, 1);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        total = rs.getLong(1);
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                int idx = bindParams(ps, params, 1);
                ps.setInt(idx++, safeSize);
                ps.setInt(idx, offset);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        items.add(mapRequest(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim kiem phieu muon: " + e.getMessage(), e);
        }
        return PagedResult.of(items, safePage, safeSize, total);
    }

    private int bindParams(PreparedStatement ps, List<Object> params, int start) throws SQLException {
        int idx = start;
        for (Object p : params) {
            if (p instanceof String s) {
                ps.setString(idx++, s);
            } else if (p instanceof Integer i) {
                ps.setInt(idx++, i);
            } else {
                ps.setObject(idx++, p);
            }
        }
        return idx;
    }

    /** So ban sao doc gia dang giu (detail BORROWED thuoc phieu chua ket thuc). */
    public int countBorrowedCopiesByReader(int readerId) {
        String sql = "SELECT COUNT(*) FROM borrow_details d "
                + "JOIN borrow_requests r ON r.id = d.borrow_request_id "
                + "WHERE r.reader_id = ? AND d.status IN ('BORROWED', 'PENDING') "
                + "AND r.status IN ('PENDING', 'APPROVED', 'BORROWED', 'PARTIAL_RETURNED', 'OVERDUE')";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, readerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new AppException("Loi dem sach dang muon: " + e.getMessage(), e);
        }
    }

    public int countBorrowedCopiesByReader(Connection conn, int readerId) {
        String sql = "SELECT COUNT(*) FROM borrow_details d "
                + "JOIN borrow_requests r ON r.id = d.borrow_request_id "
                + "WHERE r.reader_id = ? AND d.status IN ('BORROWED', 'PENDING') "
                + "AND r.status IN ('PENDING', 'APPROVED', 'BORROWED', 'PARTIAL_RETURNED', 'OVERDUE')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, readerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new AppException("Loi dem sach dang muon: " + e.getMessage(), e);
        }
    }

    public int insert(BorrowRequest request) {
        try (Connection conn = getConnection()) {
            return insertRequest(conn, request);
        } catch (SQLException e) {
            throw new AppException("Loi them phieu muon: " + e.getMessage(), e);
        }
    }

    public int insertRequest(Connection conn, BorrowRequest request) {
        String sql = "INSERT INTO borrow_requests(request_code, reader_id, librarian_id, status, "
                + "approve_date, borrow_date, due_date, return_date, notes) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setString(1, request.getRequestCode());
            ps.setInt(2, request.getReaderId());
            setIntOrNull(ps, 3, request.getLibrarianId());
            ps.setString(4, request.getStatus() == null ? "PENDING" : request.getStatus());
            setTimestampOrNull(ps, 5, request.getApproveDate());
            setDateOrNull(ps, 6, request.getBorrowDate());
            setDateOrNull(ps, 7, request.getDueDate());
            setDateOrNull(ps, 8, request.getReturnDate());
            setStringOrNull(ps, 9, request.getNotes());
            ps.executeUpdate();
            int id = generatedId(ps);
            request.setId(id);
            return id;
        } catch (SQLException e) {
            throw new AppException("Loi them phieu muon: " + e.getMessage(), e);
        }
    }

    public boolean update(BorrowRequest request) {
        try (Connection conn = getConnection()) {
            return updateRequest(conn, request);
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat phieu muon: " + e.getMessage(), e);
        }
    }

    public boolean updateRequest(Connection conn, BorrowRequest request) {
        String sql = "UPDATE borrow_requests SET reader_id = ?, librarian_id = ?, status = ?, "
                + "approve_date = ?, borrow_date = ?, due_date = ?, return_date = ?, notes = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, request.getReaderId());
            setIntOrNull(ps, 2, request.getLibrarianId());
            ps.setString(3, request.getStatus());
            setTimestampOrNull(ps, 4, request.getApproveDate());
            setDateOrNull(ps, 5, request.getBorrowDate());
            setDateOrNull(ps, 6, request.getDueDate());
            setDateOrNull(ps, 7, request.getReturnDate());
            setStringOrNull(ps, 8, request.getNotes());
            ps.setInt(9, request.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat phieu muon: " + e.getMessage(), e);
        }
    }

    // ---------------- BorrowDetail ----------------

    public List<BorrowDetail> findDetailsByRequest(int requestId) {
        String sql = "SELECT " + DET_COLS + " FROM borrow_details WHERE borrow_request_id = ? ORDER BY id";
        List<BorrowDetail> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapDetail(rs));
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay chi tiet phieu muon: " + e.getMessage(), e);
        }
        return list;
    }

    public List<BorrowDetail> findDetailsByRequest(Connection conn, int requestId) {
        String sql = "SELECT " + DET_COLS + " FROM borrow_details WHERE borrow_request_id = ? ORDER BY id";
        List<BorrowDetail> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapDetail(rs));
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay chi tiet phieu muon: " + e.getMessage(), e);
        }
        return list;
    }

    public BorrowDetail findDetailById(int detailId) {
        String sql = "SELECT " + DET_COLS + " FROM borrow_details WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detailId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapDetail(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim chi tiet muon: " + e.getMessage(), e);
        }
    }

    public BorrowDetail findDetailById(Connection conn, int detailId) {
        String sql = "SELECT " + DET_COLS + " FROM borrow_details WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detailId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapDetail(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim chi tiet muon: " + e.getMessage(), e);
        }
    }

    public int insertDetail(Connection conn, BorrowDetail detail) {
        String sql = "INSERT INTO borrow_details(borrow_request_id, book_copy_id, status, due_date, return_date, renewed_count) "
                + "VALUES(?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setInt(1, detail.getBorrowRequestId());
            ps.setInt(2, detail.getBookCopyId());
            ps.setString(3, detail.getStatus() == null ? "BORROWED" : detail.getStatus());
            setDateOrNull(ps, 4, detail.getDueDate());
            setDateOrNull(ps, 5, detail.getReturnDate());
            ps.setInt(6, detail.getRenewedCount());
            ps.executeUpdate();
            int id = generatedId(ps);
            detail.setId(id);
            return id;
        } catch (SQLException e) {
            throw new AppException("Loi them chi tiet muon: " + e.getMessage(), e);
        }
    }

    public boolean updateDetail(Connection conn, BorrowDetail detail) {
        String sql = "UPDATE borrow_details SET status = ?, due_date = ?, return_date = ?, renewed_count = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, detail.getStatus());
            setDateOrNull(ps, 2, detail.getDueDate());
            setDateOrNull(ps, 3, detail.getReturnDate());
            ps.setInt(4, detail.getRenewedCount());
            ps.setInt(5, detail.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat chi tiet muon: " + e.getMessage(), e);
        }
    }

    public boolean updateDetail(BorrowDetail detail) {
        try (Connection conn = getConnection()) {
            return updateDetail(conn, detail);
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat chi tiet muon: " + e.getMessage(), e);
        }
    }

    /** Xoa cac detail cua phieu (khi tu choi/huy phieu chua muon). Dung trong transaction. */
    public int deleteDetailsByRequest(Connection conn, int requestId) {
        String sql = "DELETE FROM borrow_details WHERE borrow_request_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Loi xoa chi tiet muon: " + e.getMessage(), e);
        }
    }

    // ---------------- Map ----------------

    static BorrowRequest mapRequest(ResultSet rs) throws SQLException {
        BorrowRequest r = new BorrowRequest();
        r.setId(rs.getInt("id"));
        r.setRequestCode(rs.getString("request_code"));
        r.setReaderId(rs.getInt("reader_id"));
        r.setLibrarianId(nullableInt(rs, "librarian_id"));
        r.setStatus(rs.getString("status"));
        r.setRequestDate(toLocalDateTime(rs.getTimestamp("request_date")));
        r.setApproveDate(toLocalDateTime(rs.getTimestamp("approve_date")));
        r.setBorrowDate(toLocalDate(rs.getDate("borrow_date")));
        r.setDueDate(toLocalDate(rs.getDate("due_date")));
        r.setReturnDate(toLocalDate(rs.getDate("return_date")));
        r.setNotes(rs.getString("notes"));
        r.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        r.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        return r;
    }

    static BorrowDetail mapDetail(ResultSet rs) throws SQLException {
        BorrowDetail d = new BorrowDetail();
        d.setId(rs.getInt("id"));
        d.setBorrowRequestId(rs.getInt("borrow_request_id"));
        d.setBookCopyId(rs.getInt("book_copy_id"));
        d.setStatus(rs.getString("status"));
        d.setDueDate(toLocalDate(rs.getDate("due_date")));
        d.setReturnDate(toLocalDate(rs.getDate("return_date")));
        d.setRenewedCount(rs.getInt("renewed_count"));
        d.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        d.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        return d;
    }
}
