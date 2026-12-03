package com.library.dao;

import com.library.exception.AppException;
import com.library.model.AuditLog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO bang audit_logs (chi ghi + doc, khong sua/xoa lich su). */
public class AuditLogDao extends BaseDao {

    private static final String COLS = "id, user_id, action, entity_type, entity_id, details, ip_address, created_at";

    public int insert(AuditLog log) {
        try (Connection conn = getConnection()) {
            return insert(conn, log);
        } catch (SQLException e) {
            throw new AppException("Loi ghi audit log: " + e.getMessage(), e);
        }
    }

    public int insert(Connection conn, AuditLog log) {
        String sql = "INSERT INTO audit_logs(user_id, action, entity_type, entity_id, details, ip_address) "
                + "VALUES(?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            setIntOrNull(ps, 1, log.getUserId());
            ps.setString(2, log.getAction());
            setStringOrNull(ps, 3, log.getEntityType());
            setIntOrNull(ps, 4, log.getEntityId());
            setStringOrNull(ps, 5, log.getDetails());
            setStringOrNull(ps, 6, log.getIpAddress());
            ps.executeUpdate();
            int id = generatedId(ps);
            log.setId(id);
            return id;
        } catch (SQLException e) {
            throw new AppException("Loi ghi audit log: " + e.getMessage(), e);
        }
    }

    public AuditLog findById(int id) {
        String sql = "SELECT " + COLS + " FROM audit_logs WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim audit log: " + e.getMessage(), e);
        }
    }

    public List<AuditLog> findAll() {
        return findRecent(500);
    }

    public List<AuditLog> findRecent(int limit) {
        String sql = "SELECT " + COLS + " FROM audit_logs ORDER BY id DESC LIMIT ?";
        List<AuditLog> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay audit log: " + e.getMessage(), e);
        }
        return list;
    }

    static AuditLog mapRow(ResultSet rs) throws SQLException {
        AuditLog a = new AuditLog();
        a.setId(rs.getInt("id"));
        a.setUserId(nullableInt(rs, "user_id"));
        a.setAction(rs.getString("action"));
        a.setEntityType(rs.getString("entity_type"));
        a.setEntityId(nullableInt(rs, "entity_id"));
        a.setDetails(rs.getString("details"));
        a.setIpAddress(rs.getString("ip_address"));
        a.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        return a;
    }
}
