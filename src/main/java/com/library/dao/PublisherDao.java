package com.library.dao;

import com.library.exception.AppException;
import com.library.model.Publisher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO bang publishers. */
public class PublisherDao extends BaseDao {

    private static final String COLS = "id, name, address, phone, email, created_at, updated_at, deleted_at";

    public Publisher findById(int id) {
        String sql = "SELECT " + COLS + " FROM publishers WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim NXB: " + e.getMessage(), e);
        }
    }

    public List<Publisher> findAll() {
        String sql = "SELECT " + COLS + " FROM publishers WHERE deleted_at IS NULL ORDER BY name";
        List<Publisher> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay danh sach NXB: " + e.getMessage(), e);
        }
        return list;
    }

    public Publisher findByName(String name) {
        String sql = "SELECT " + COLS + " FROM publishers WHERE name = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim NXB theo ten: " + e.getMessage(), e);
        }
    }

    public int insert(Publisher publisher) {
        String sql = "INSERT INTO publishers(name, address, phone, email) VALUES(?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setString(1, publisher.getName());
            setStringOrNull(ps, 2, publisher.getAddress());
            setStringOrNull(ps, 3, publisher.getPhone());
            setStringOrNull(ps, 4, publisher.getEmail());
            ps.executeUpdate();
            int id = generatedId(ps);
            publisher.setId(id);
            return id;
        } catch (SQLException e) {
            throw new AppException("Loi them NXB: " + e.getMessage(), e);
        }
    }

    public boolean update(Publisher publisher) {
        String sql = "UPDATE publishers SET name = ?, address = ?, phone = ?, email = ? "
                + "WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, publisher.getName());
            setStringOrNull(ps, 2, publisher.getAddress());
            setStringOrNull(ps, 3, publisher.getPhone());
            setStringOrNull(ps, 4, publisher.getEmail());
            ps.setInt(5, publisher.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat NXB: " + e.getMessage(), e);
        }
    }

    public boolean softDelete(int id) {
        String sql = "UPDATE publishers SET deleted_at = NOW() WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi xoa NXB: " + e.getMessage(), e);
        }
    }

    static Publisher mapRow(ResultSet rs) throws SQLException {
        Publisher p = new Publisher();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setAddress(rs.getString("address"));
        p.setPhone(rs.getString("phone"));
        p.setEmail(rs.getString("email"));
        p.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        p.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        p.setDeletedAt(toLocalDateTime(rs.getTimestamp("deleted_at")));
        return p;
    }
}
