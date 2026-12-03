package com.library.dao;

import com.library.exception.AppException;
import com.library.model.Author;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO bang authors. */
public class AuthorDao extends BaseDao {

    private static final String COLS = "id, name, bio, birth_year, created_at, updated_at, deleted_at";

    public Author findById(int id) {
        String sql = "SELECT " + COLS + " FROM authors WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim tac gia: " + e.getMessage(), e);
        }
    }

    public List<Author> findAll() {
        String sql = "SELECT " + COLS + " FROM authors WHERE deleted_at IS NULL ORDER BY name";
        List<Author> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay danh sach tac gia: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Author> findByNameLike(String keyword) {
        String sql = "SELECT " + COLS + " FROM authors WHERE deleted_at IS NULL AND name LIKE ? ORDER BY name";
        List<Author> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim tac gia theo ten: " + e.getMessage(), e);
        }
        return list;
    }

    public int insert(Author author) {
        String sql = "INSERT INTO authors(name, bio, birth_year) VALUES(?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setString(1, author.getName());
            setStringOrNull(ps, 2, author.getBio());
            setIntOrNull(ps, 3, author.getBirthYear());
            ps.executeUpdate();
            int id = generatedId(ps);
            author.setId(id);
            return id;
        } catch (SQLException e) {
            throw new AppException("Loi them tac gia: " + e.getMessage(), e);
        }
    }

    public boolean update(Author author) {
        String sql = "UPDATE authors SET name = ?, bio = ?, birth_year = ? WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, author.getName());
            setStringOrNull(ps, 2, author.getBio());
            setIntOrNull(ps, 3, author.getBirthYear());
            ps.setInt(4, author.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat tac gia: " + e.getMessage(), e);
        }
    }

    public boolean softDelete(int id) {
        String sql = "UPDATE authors SET deleted_at = NOW() WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi xoa tac gia: " + e.getMessage(), e);
        }
    }

    static Author mapRow(ResultSet rs) throws SQLException {
        Author a = new Author();
        a.setId(rs.getInt("id"));
        a.setName(rs.getString("name"));
        a.setBio(rs.getString("bio"));
        a.setBirthYear(nullableInt(rs, "birth_year"));
        a.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        a.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        a.setDeletedAt(toLocalDateTime(rs.getTimestamp("deleted_at")));
        return a;
    }
}
