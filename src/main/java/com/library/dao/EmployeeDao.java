package com.library.dao;

import com.library.exception.AppException;
import com.library.model.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO bang employees. */
public class EmployeeDao extends BaseDao {

    private static final String COLS = "id, user_id, employee_code, full_name, email, phone, position, "
            + "hire_date, status, created_at, updated_at, deleted_at";

    public Employee findById(int id) {
        String sql = "SELECT " + COLS + " FROM employees WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim nhan vien theo id: " + e.getMessage(), e);
        }
    }

    public List<Employee> findAll() {
        String sql = "SELECT " + COLS + " FROM employees WHERE deleted_at IS NULL ORDER BY id";
        List<Employee> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay danh sach nhan vien: " + e.getMessage(), e);
        }
        return list;
    }

    public Employee findByUserId(int userId) {
        String sql = "SELECT " + COLS + " FROM employees WHERE user_id = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim nhan vien theo user_id: " + e.getMessage(), e);
        }
    }

    public Employee findByCode(String code) {
        String sql = "SELECT " + COLS + " FROM employees WHERE employee_code = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim nhan vien theo ma: " + e.getMessage(), e);
        }
    }

    public int insert(Employee emp) {
        String sql = "INSERT INTO employees(user_id, employee_code, full_name, email, phone, position, hire_date, status) "
                + "VALUES(?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setInt(1, emp.getUserId());
            ps.setString(2, emp.getEmployeeCode());
            ps.setString(3, emp.getFullName());
            ps.setString(4, emp.getEmail());
            setStringOrNull(ps, 5, emp.getPhone());
            ps.setString(6, emp.getPosition() == null ? "LIBRARIAN" : emp.getPosition());
            setDateOrNull(ps, 7, emp.getHireDate());
            ps.setString(8, emp.getStatus() == null ? "ACTIVE" : emp.getStatus());
            ps.executeUpdate();
            int id = generatedId(ps);
            emp.setId(id);
            return id;
        } catch (SQLException e) {
            throw new AppException("Loi them nhan vien: " + e.getMessage(), e);
        }
    }

    public boolean update(Employee emp) {
        String sql = "UPDATE employees SET full_name = ?, email = ?, phone = ?, position = ?, "
                + "hire_date = ?, status = ? WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emp.getFullName());
            ps.setString(2, emp.getEmail());
            setStringOrNull(ps, 3, emp.getPhone());
            ps.setString(4, emp.getPosition());
            setDateOrNull(ps, 5, emp.getHireDate());
            ps.setString(6, emp.getStatus());
            ps.setInt(7, emp.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat nhan vien: " + e.getMessage(), e);
        }
    }

    public boolean softDelete(int id) {
        String sql = "UPDATE employees SET deleted_at = NOW() WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi xoa nhan vien: " + e.getMessage(), e);
        }
    }

    static Employee mapRow(ResultSet rs) throws SQLException {
        Employee e = new Employee();
        e.setId(rs.getInt("id"));
        e.setUserId(rs.getInt("user_id"));
        e.setEmployeeCode(rs.getString("employee_code"));
        e.setFullName(rs.getString("full_name"));
        e.setEmail(rs.getString("email"));
        e.setPhone(rs.getString("phone"));
        e.setPosition(rs.getString("position"));
        e.setHireDate(toLocalDate(rs.getDate("hire_date")));
        e.setStatus(rs.getString("status"));
        e.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        e.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        e.setDeletedAt(toLocalDateTime(rs.getTimestamp("deleted_at")));
        return e;
    }
}
