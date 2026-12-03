package com.library.dao;

import com.library.dto.PagedResult;
import com.library.exception.AppException;
import com.library.model.Fine;
import com.library.model.FinePayment;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO bang fines + fine_payments. */
public class FineDao extends BaseDao {

    private static final String COLS = "id, reader_id, borrow_request_id, borrow_detail_id, type, amount, "
            + "paid_amount, status, created_at, updated_at";

    public Fine findById(int id) {
        String sql = "SELECT " + COLS + " FROM fines WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim phat: " + e.getMessage(), e);
        }
    }

    public Fine findById(Connection conn, int id) {
        String sql = "SELECT " + COLS + " FROM fines WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim phat: " + e.getMessage(), e);
        }
    }

    public List<Fine> findAll() {
        String sql = "SELECT " + COLS + " FROM fines ORDER BY id DESC";
        List<Fine> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay danh sach phat: " + e.getMessage(), e);
        }
        return list;
    }

    /** Cac khoan phat chua tra het cua doc gia (UNPAID / PARTIAL). */
    public List<Fine> findUnpaidByReader(int readerId) {
        String sql = "SELECT " + COLS + " FROM fines WHERE reader_id = ? AND status IN ('UNPAID', 'PARTIAL') ORDER BY id";
        List<Fine> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, readerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay phat chua tra: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Fine> findByReader(int readerId) {
        String sql = "SELECT " + COLS + " FROM fines WHERE reader_id = ? ORDER BY id DESC";
        List<Fine> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, readerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay phat cua doc gia: " + e.getMessage(), e);
        }
        return list;
    }

    /** Phat da ton tai cho 1 borrow_detail + loai (chong tao trung, BR-TRA-02). Null neu chua co. */
    public Fine findByDetailAndType(int detailId, String type) {
        String sql = "SELECT " + COLS + " FROM fines WHERE borrow_detail_id = ? AND type = ? LIMIT 1";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detailId);
            ps.setString(2, type);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim phat theo detail: " + e.getMessage(), e);
        }
    }

    public Fine findByDetailAndType(Connection conn, int detailId, String type) {
        String sql = "SELECT " + COLS + " FROM fines WHERE borrow_detail_id = ? AND type = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detailId);
            ps.setString(2, type);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim phat theo detail: " + e.getMessage(), e);
        }
    }

    public PagedResult<Fine> listAll(String status, int page, int pageSize) {
        int safePage = Math.max(1, page);
        int safeSize = pageSize <= 0 ? 10 : pageSize;
        int offset = (safePage - 1) * safeSize;
        String where = (status == null || status.isBlank()) ? "" : "WHERE status = ?";
        String countSql = "SELECT COUNT(*) FROM fines " + where;
        String sql = "SELECT " + COLS + " FROM fines " + where + " ORDER BY id DESC LIMIT ? OFFSET ?";
        long total = 0;
        List<Fine> items = new ArrayList<>();
        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(countSql)) {
                if (!where.isEmpty()) {
                    ps.setString(1, status.trim());
                }
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        total = rs.getLong(1);
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                int idx = 1;
                if (!where.isEmpty()) {
                    ps.setString(idx++, status.trim());
                }
                ps.setInt(idx++, safeSize);
                ps.setInt(idx, offset);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        items.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay danh sach phat: " + e.getMessage(), e);
        }
        return PagedResult.of(items, safePage, safeSize, total);
    }

    /** Tong tien phat chua tra het cua doc gia. */
    public BigDecimal totalUnpaid(int readerId) {
        String sql = "SELECT COALESCE(SUM(amount - paid_amount), 0) FROM fines "
                + "WHERE reader_id = ? AND status IN ('UNPAID', 'PARTIAL')";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, readerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tinh tong phat chua tra: " + e.getMessage(), e);
        }
    }

    public int insert(Fine fine) {
        try (Connection conn = getConnection()) {
            return insert(conn, fine);
        } catch (SQLException e) {
            throw new AppException("Loi them phat: " + e.getMessage(), e);
        }
    }

    public int insert(Connection conn, Fine fine) {
        String sql = "INSERT INTO fines(reader_id, borrow_request_id, borrow_detail_id, type, amount, paid_amount, status) "
                + "VALUES(?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setInt(1, fine.getReaderId());
            setIntOrNull(ps, 2, fine.getBorrowRequestId());
            setIntOrNull(ps, 3, fine.getBorrowDetailId());
            ps.setString(4, fine.getType());
            ps.setBigDecimal(5, fine.getAmount());
            ps.setBigDecimal(6, fine.getPaidAmount() == null ? BigDecimal.ZERO : fine.getPaidAmount());
            ps.setString(7, fine.getStatus() == null ? "UNPAID" : fine.getStatus());
            ps.executeUpdate();
            int id = generatedId(ps);
            fine.setId(id);
            return id;
        } catch (SQLException e) {
            throw new AppException("Loi them phat: " + e.getMessage(), e);
        }
    }

    public boolean update(Fine fine) {
        try (Connection conn = getConnection()) {
            return update(conn, fine);
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat phat: " + e.getMessage(), e);
        }
    }

    public boolean update(Connection conn, Fine fine) {
        String sql = "UPDATE fines SET amount = ?, paid_amount = ?, status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, fine.getAmount());
            ps.setBigDecimal(2, fine.getPaidAmount());
            ps.setString(3, fine.getStatus());
            ps.setInt(4, fine.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat phat: " + e.getMessage(), e);
        }
    }

    public int insertPayment(Connection conn, FinePayment payment) {
        String sql = "INSERT INTO fine_payments(fine_id, amount, payment_method, paid_by, note) VALUES(?, ?, ?, ?, ?)";
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setInt(1, payment.getFineId());
            ps.setBigDecimal(2, payment.getAmount());
            ps.setString(3, payment.getPaymentMethod() == null ? "CASH" : payment.getPaymentMethod());
            setIntOrNull(ps, 4, payment.getPaidBy());
            setStringOrNull(ps, 5, payment.getNote());
            ps.executeUpdate();
            int id = generatedId(ps);
            payment.setId(id);
            return id;
        } catch (SQLException e) {
            throw new AppException("Loi them thanh toan phat: " + e.getMessage(), e);
        }
    }

    public int insertPayment(FinePayment payment) {
        try (Connection conn = getConnection()) {
            return insertPayment(conn, payment);
        } catch (SQLException e) {
            throw new AppException("Loi them thanh toan phat: " + e.getMessage(), e);
        }
    }

    public List<FinePayment> findPaymentsByFine(int fineId) {
        String sql = "SELECT id, fine_id, amount, payment_method, paid_by, payment_date, note, created_at "
                + "FROM fine_payments WHERE fine_id = ? ORDER BY id";
        List<FinePayment> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fineId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    FinePayment p = new FinePayment();
                    p.setId(rs.getInt("id"));
                    p.setFineId(rs.getInt("fine_id"));
                    p.setAmount(rs.getBigDecimal("amount"));
                    p.setPaymentMethod(rs.getString("payment_method"));
                    p.setPaidBy(nullableInt(rs, "paid_by"));
                    p.setPaymentDate(toLocalDateTime(rs.getTimestamp("payment_date")));
                    p.setNote(rs.getString("note"));
                    p.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay lich su thanh toan: " + e.getMessage(), e);
        }
        return list;
    }

    static Fine mapRow(ResultSet rs) throws SQLException {
        Fine f = new Fine();
        f.setId(rs.getInt("id"));
        f.setReaderId(rs.getInt("reader_id"));
        f.setBorrowRequestId(nullableInt(rs, "borrow_request_id"));
        f.setBorrowDetailId(nullableInt(rs, "borrow_detail_id"));
        f.setType(rs.getString("type"));
        f.setAmount(rs.getBigDecimal("amount"));
        f.setPaidAmount(rs.getBigDecimal("paid_amount"));
        f.setStatus(rs.getString("status"));
        f.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        f.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        return f;
    }
}
