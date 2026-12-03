package com.library.dao;

import com.library.exception.AppException;
import com.library.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO bang categories. */
public class CategoryDao extends BaseDao {

    private static final String COLS = "id, name, description, created_at, updated_at, deleted_at";

    public Category findById(int id) {
        String sql = "SELECT " + COLS + " FROM categories WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim danh muc: " + e.getMessage(), e);
        }
    }

    public List<Category> findAll() {
        String sql = "SELECT " + COLS + " FROM categories WHERE deleted_at IS NULL ORDER BY name";
        List<Category> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay danh sach danh muc: " + e.getMessage(), e);
        }
        return list;
    }

    public Category findByName(String name) {
        String sql = "SELECT " + COLS + " FROM categories WHERE name = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim danh muc theo ten: " + e.getMessage(), e);
        }
    }

    public int insert(Category category) {
        String sql = "INSERT INTO categories(name, description) VALUES(?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setString(1, category.getName());
            setStringOrNull(ps, 2, category.getDescription());
            ps.executeUpdate();
            int id = generatedId(ps);
            category.setId(id);
            return id;
        } catch (SQLException e) {
            throw new AppException("Loi them danh muc: " + e.getMessage(), e);
        }
    }

    public boolean update(Category category) {
        String sql = "UPDATE categories SET name = ?, description = ? WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category.getName());
            setStringOrNull(ps, 2, category.getDescription());
            ps.setInt(3, category.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat danh muc: " + e.getMessage(), e);
        }
    }

    public boolean softDelete(int id) {
        String sql = "UPDATE categories SET deleted_at = NOW() WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi xoa danh muc: " + e.getMessage(), e);
        }
    }

    static Category mapRow(ResultSet rs) throws SQLException {
        Category c = new Category();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setDescription(rs.getString("description"));
        c.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        c.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        c.setDeletedAt(toLocalDateTime(rs.getTimestamp("deleted_at")));
        return c;
    }
}
