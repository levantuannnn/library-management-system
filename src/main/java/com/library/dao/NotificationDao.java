package com.library.dao;

import com.library.exception.AppException;
import com.library.model.Notification;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO bang notifications. */
public class NotificationDao extends BaseDao {

    private static final String COLS = "id, user_id, title, message, type, is_read, related_id, created_at";

    public Notification findById(int id) {
        String sql = "SELECT " + COLS + " FROM notifications WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim thong bao: " + e.getMessage(), e);
        }
    }

    public List<Notification> findAll() {
        String sql = "SELECT " + COLS + " FROM notifications ORDER BY id DESC LIMIT 500";
        List<Notification> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay danh sach thong bao: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Notification> findByUser(int userId, boolean unreadOnly) {
        String sql = "SELECT " + COLS + " FROM notifications WHERE user_id = ?"
                + (unreadOnly ? " AND is_read = 0" : "") + " ORDER BY id DESC LIMIT 100";
        List<Notification> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay thong bao cua user: " + e.getMessage(), e);
        }
        return list;
    }

    public int insert(Notification notification) {
        try (Connection conn = getConnection()) {
            return insert(conn, notification);
        } catch (SQLException e) {
            throw new AppException("Loi them thong bao: " + e.getMessage(), e);
        }
    }

    public int insert(Connection conn, Notification notification) {
        String sql = "INSERT INTO notifications(user_id, title, message, type, is_read, related_id) VALUES(?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setInt(1, notification.getUserId());
            ps.setString(2, notification.getTitle());
            ps.setString(3, notification.getMessage());
            ps.setString(4, notification.getType() == null ? "INFO" : notification.getType());
            ps.setInt(5, notification.isRead() ? 1 : 0);
            setIntOrNull(ps, 6, notification.getRelatedId());
            ps.executeUpdate();
            int id = generatedId(ps);
            notification.setId(id);
            return id;
        } catch (SQLException e) {
            throw new AppException("Loi them thong bao: " + e.getMessage(), e);
        }
    }

    /** Danh dau da doc, chi cho dung chu so huu (userId). */
    public boolean markRead(int id, int userId) {
        String sql = "UPDATE notifications SET is_read = 1 WHERE id = ? AND user_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi danh dau da doc: " + e.getMessage(), e);
        }
    }

    public int countUnread(int userId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = 0";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new AppException("Loi dem thong bao chua doc: " + e.getMessage(), e);
        }
    }

    public boolean update(Notification notification) {
        String sql = "UPDATE notifications SET title = ?, message = ?, type = ?, is_read = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, notification.getTitle());
            ps.setString(2, notification.getMessage());
            ps.setString(3, notification.getType());
            ps.setInt(4, notification.isRead() ? 1 : 0);
            ps.setInt(5, notification.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat thong bao: " + e.getMessage(), e);
        }
    }

    static Notification mapRow(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId(rs.getInt("id"));
        n.setUserId(rs.getInt("user_id"));
        n.setTitle(rs.getString("title"));
        n.setMessage(rs.getString("message"));
        n.setType(rs.getString("type"));
        n.setRead(rs.getInt("is_read") == 1);
        n.setRelatedId(nullableInt(rs, "related_id"));
        n.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        return n;
    }
}
