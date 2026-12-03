package com.library.dao;

import com.library.exception.AppException;
import com.library.model.User;
import com.library.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO bang users (join roles de lay roleName). */
public class UserDao extends BaseDao {

    private static final String COLS = "u.id, u.username, u.password_hash, u.full_name, u.email, u.phone, "
            + "u.role_id, r.name AS role_name, u.status, u.created_at, u.updated_at, u.deleted_at";
    private static final String FROM = "FROM users u LEFT JOIN roles r ON r.id = u.role_id ";

    public User findById(int id) {
        String sql = "SELECT " + COLS + " " + FROM + "WHERE u.id = ? AND u.deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim user theo id: " + e.getMessage(), e);
        }
    }

    public List<User> findAll() {
        String sql = "SELECT " + COLS + " " + FROM + "WHERE u.deleted_at IS NULL ORDER BY u.id";
        List<User> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay danh sach user: " + e.getMessage(), e);
        }
        return list;
    }

    public User findByUsername(String username) {
        String sql = "SELECT " + COLS + " " + FROM + "WHERE u.username = ? AND u.deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim user theo username: " + e.getMessage(), e);
        }
    }

    public User findByEmail(String email) {
        String sql = "SELECT " + COLS + " " + FROM + "WHERE u.email = ? AND u.deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim user theo email: " + e.getMessage(), e);
        }
    }

    /** Tra id cua role theo ten (ADMIN/LIBRARIAN/READER), 0 neu khong co. */
    public int findRoleIdByName(String roleName) {
        String sql = "SELECT id FROM roles WHERE name = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roleName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id") : 0;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim role: " + e.getMessage(), e);
        }
    }

    public int insert(User user) {
        try (Connection conn = getConnection()) {
            return insert(conn, user);
        } catch (SQLException e) {
            throw new AppException("Loi them user: " + e.getMessage(), e);
        }
    }

    /** Dung trong transaction: KHONG dong connection truyen vao. */
    public int insert(Connection conn, User user) {
        String sql = "INSERT INTO users(username, password_hash, full_name, email, phone, role_id, status) "
                + "VALUES(?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getEmail());
            setStringOrNull(ps, 5, user.getPhone());
            ps.setInt(6, user.getRoleId());
            ps.setString(7, user.getStatus() == null ? "ACTIVE" : user.getStatus());
            ps.executeUpdate();
            int id = generatedId(ps);
            user.setId(id);
            return id;
        } catch (SQLException e) {
            throw new AppException("Loi them user: " + e.getMessage(), e);
        }
    }

    public boolean update(User user) {
        try (Connection conn = getConnection()) {
            return update(conn, user);
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat user: " + e.getMessage(), e);
        }
    }

    public boolean update(Connection conn, User user) {
        String sql = "UPDATE users SET username = ?, full_name = ?, email = ?, phone = ?, role_id = ?, status = ? "
                + "WHERE id = ? AND deleted_at IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getFullName());
            ps.setString(3, user.getEmail());
            setStringOrNull(ps, 4, user.getPhone());
            ps.setInt(5, user.getRoleId());
            ps.setString(6, user.getStatus());
            ps.setInt(7, user.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat user: " + e.getMessage(), e);
        }
    }

    public boolean updatePassword(int userId, String passwordHash) {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi doi mat khau: " + e.getMessage(), e);
        }
    }

    /** Xoa mem: set deleted_at = NOW(). */
    public boolean softDelete(int id) {
        String sql = "UPDATE users SET deleted_at = NOW() WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi xoa user: " + e.getMessage(), e);
        }
    }

    static User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setRoleId(rs.getInt("role_id"));
        try {
            u.setRoleName(rs.getString("role_name"));
        } catch (SQLException ignored) {
            // Query khong join roles
        }
        u.setStatus(rs.getString("status"));
        u.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        u.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        u.setDeletedAt(toLocalDateTime(rs.getTimestamp("deleted_at")));
        return u;
    }
}
