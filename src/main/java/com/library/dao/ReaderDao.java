package com.library.dao;

import com.library.dto.PagedResult;
import com.library.exception.AppException;
import com.library.model.Reader;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO bang readers. */
public class ReaderDao extends BaseDao {

    private static final String COLS = "id, user_id, reader_code, full_name, email, phone, address, "
            + "date_of_birth, registered_date, status, created_at, updated_at, deleted_at";

    public Reader findById(int id) {
        String sql = "SELECT " + COLS + " FROM readers WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim doc gia theo id: " + e.getMessage(), e);
        }
    }

    public Reader findById(Connection conn, int id) {
        String sql = "SELECT " + COLS + " FROM readers WHERE id = ? AND deleted_at IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim doc gia theo id: " + e.getMessage(), e);
        }
    }

    public List<Reader> findAll() {
        String sql = "SELECT " + COLS + " FROM readers WHERE deleted_at IS NULL ORDER BY id";
        List<Reader> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay danh sach doc gia: " + e.getMessage(), e);
        }
        return list;
    }

    public Reader findByUserId(int userId) {
        String sql = "SELECT " + COLS + " FROM readers WHERE user_id = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim doc gia theo user_id: " + e.getMessage(), e);
        }
    }

    public Reader findByCode(String code) {
        String sql = "SELECT " + COLS + " FROM readers WHERE reader_code = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim doc gia theo ma: " + e.getMessage(), e);
        }
    }

    public Reader findByEmail(String email) {
        String sql = "SELECT " + COLS + " FROM readers WHERE email = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim doc gia theo email: " + e.getMessage(), e);
        }
    }

    public PagedResult<Reader> search(String keyword, int page, int pageSize) {
        int safePage = Math.max(1, page);
        int safeSize = pageSize <= 0 ? 10 : pageSize;
        int offset = (safePage - 1) * safeSize;
        String like = (keyword == null || keyword.isBlank()) ? null : "%" + keyword.trim() + "%";
        String where = "WHERE deleted_at IS NULL"
                + (like != null ? " AND (full_name LIKE ? OR reader_code LIKE ? OR email LIKE ? OR phone LIKE ?)" : "");
        String countSql = "SELECT COUNT(*) FROM readers " + where;
        String sql = "SELECT " + COLS + " FROM readers " + where + " ORDER BY id DESC LIMIT ? OFFSET ?";
        long total = 0;
        List<Reader> items = new ArrayList<>();
        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(countSql)) {
                bindLike(ps, like);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        total = rs.getLong(1);
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                int idx = bindLike(ps, like);
                ps.setInt(idx++, safeSize);
                ps.setInt(idx, offset);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        items.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim kiem doc gia: " + e.getMessage(), e);
        }
        return PagedResult.of(items, safePage, safeSize, total);
    }

    private int bindLike(PreparedStatement ps, String like) throws SQLException {
        if (like == null) {
            return 1;
        }
        for (int i = 1; i <= 4; i++) {
            ps.setString(i, like);
        }
        return 5;
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM readers WHERE deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new AppException("Loi dem doc gia: " + e.getMessage(), e);
        }
    }

    public int insert(Reader reader) {
        try (Connection conn = getConnection()) {
            return insert(conn, reader);
        } catch (SQLException e) {
            throw new AppException("Loi them doc gia: " + e.getMessage(), e);
        }
    }

    public int insert(Connection conn, Reader reader) {
        String sql = "INSERT INTO readers(user_id, reader_code, full_name, email, phone, address, "
                + "date_of_birth, registered_date, status) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            setIntOrNull(ps, 1, reader.getUserId());
            ps.setString(2, reader.getReaderCode());
            ps.setString(3, reader.getFullName());
            ps.setString(4, reader.getEmail());
            setStringOrNull(ps, 5, reader.getPhone());
            setStringOrNull(ps, 6, reader.getAddress());
            setDateOrNull(ps, 7, reader.getDateOfBirth());
            setDateOrNull(ps, 8, reader.getRegisteredDate());
            ps.setString(9, reader.getStatus() == null ? "ACTIVE" : reader.getStatus());
            ps.executeUpdate();
            int id = generatedId(ps);
            reader.setId(id);
            return id;
        } catch (SQLException e) {
            throw new AppException("Loi them doc gia: " + e.getMessage(), e);
        }
    }

    public boolean update(Reader reader) {
        try (Connection conn = getConnection()) {
            return update(conn, reader);
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat doc gia: " + e.getMessage(), e);
        }
    }

    public boolean update(Connection conn, Reader reader) {
        String sql = "UPDATE readers SET full_name = ?, email = ?, phone = ?, address = ?, "
                + "date_of_birth = ?, status = ? WHERE id = ? AND deleted_at IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reader.getFullName());
            ps.setString(2, reader.getEmail());
            setStringOrNull(ps, 3, reader.getPhone());
            setStringOrNull(ps, 4, reader.getAddress());
            setDateOrNull(ps, 5, reader.getDateOfBirth());
            ps.setString(6, reader.getStatus());
            ps.setInt(7, reader.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat doc gia: " + e.getMessage(), e);
        }
    }

    public boolean softDelete(int id) {
        String sql = "UPDATE readers SET deleted_at = NOW() WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi xoa doc gia: " + e.getMessage(), e);
        }
    }

    static Reader mapRow(ResultSet rs) throws SQLException {
        Reader r = new Reader();
        r.setId(rs.getInt("id"));
        r.setUserId(nullableInt(rs, "user_id"));
        r.setReaderCode(rs.getString("reader_code"));
        r.setFullName(rs.getString("full_name"));
        r.setEmail(rs.getString("email"));
        r.setPhone(rs.getString("phone"));
        r.setAddress(rs.getString("address"));
        r.setDateOfBirth(toLocalDate(rs.getDate("date_of_birth")));
        r.setRegisteredDate(toLocalDate(rs.getDate("registered_date")));
        r.setStatus(rs.getString("status"));
        r.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        r.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        r.setDeletedAt(toLocalDateTime(rs.getTimestamp("deleted_at")));
        return r;
    }
}
