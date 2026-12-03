package com.library.dao;

import com.library.exception.AppException;
import com.library.model.Shelf;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO bang shelves.
 * Luu y schema: bang shelves KHONG co cot deleted_at, nen softDelete(int) o day
 * thuc hien DELETE dong (chi goi khi ke khong con ban sao nao tham chieu).
 */
public class ShelfDao extends BaseDao {

    private static final String COLS = "id, code, name, location, capacity, created_at, updated_at";

    public Shelf findById(int id) {
        String sql = "SELECT " + COLS + " FROM shelves WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim ke sach: " + e.getMessage(), e);
        }
    }

    public List<Shelf> findAll() {
        String sql = "SELECT " + COLS + " FROM shelves ORDER BY code";
        List<Shelf> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay danh sach ke sach: " + e.getMessage(), e);
        }
        return list;
    }

    public Shelf findByCode(String code) {
        String sql = "SELECT " + COLS + " FROM shelves WHERE code = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim ke sach theo ma: " + e.getMessage(), e);
        }
    }

    public int insert(Shelf shelf) {
        String sql = "INSERT INTO shelves(code, name, location, capacity) VALUES(?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setString(1, shelf.getCode());
            ps.setString(2, shelf.getName());
            setStringOrNull(ps, 3, shelf.getLocation());
            ps.setInt(4, shelf.getCapacity());
            ps.executeUpdate();
            int id = generatedId(ps);
            shelf.setId(id);
            return id;
        } catch (SQLException e) {
            throw new AppException("Loi them ke sach: " + e.getMessage(), e);
        }
    }

    public boolean update(Shelf shelf) {
        String sql = "UPDATE shelves SET code = ?, name = ?, location = ?, capacity = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, shelf.getCode());
            ps.setString(2, shelf.getName());
            setStringOrNull(ps, 3, shelf.getLocation());
            ps.setInt(4, shelf.getCapacity());
            ps.setInt(5, shelf.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat ke sach: " + e.getMessage(), e);
        }
    }

    public boolean softDelete(int id) {
        // Khong co cot deleted_at trong schema -> xoa dong that.
        String sql = "DELETE FROM shelves WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi xoa ke sach: " + e.getMessage(), e);
        }
    }

    static Shelf mapRow(ResultSet rs) throws SQLException {
        Shelf s = new Shelf();
        s.setId(rs.getInt("id"));
        s.setCode(rs.getString("code"));
        s.setName(rs.getString("name"));
        s.setLocation(rs.getString("location"));
        s.setCapacity(rs.getInt("capacity"));
        s.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        s.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        return s;
    }
}
