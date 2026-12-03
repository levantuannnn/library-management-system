package com.library.dao;

import com.library.exception.AppException;
import com.library.model.ReturnRecord;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO bang return_records. */
public class ReturnDao extends BaseDao {

    private static final String COLS = "id, borrow_detail_id, returned_by, return_date, condition_on_return, "
            + "late_days, fine_amount, notes, created_at";

    public ReturnRecord findById(int id) {
        String sql = "SELECT " + COLS + " FROM return_records WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim phieu tra: " + e.getMessage(), e);
        }
    }

    public List<ReturnRecord> findAll() {
        String sql = "SELECT " + COLS + " FROM return_records ORDER BY id DESC";
        List<ReturnRecord> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay danh sach phieu tra: " + e.getMessage(), e);
        }
        return list;
    }

    public ReturnRecord findByDetailId(int detailId) {
        String sql = "SELECT " + COLS + " FROM return_records WHERE borrow_detail_id = ? ORDER BY id DESC LIMIT 1";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detailId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim phieu tra theo detail: " + e.getMessage(), e);
        }
    }

    public int insert(ReturnRecord record) {
        try (Connection conn = getConnection()) {
            return insert(conn, record);
        } catch (SQLException e) {
            throw new AppException("Loi them phieu tra: " + e.getMessage(), e);
        }
    }

    public int insert(Connection conn, ReturnRecord record) {
        String sql = "INSERT INTO return_records(borrow_detail_id, returned_by, condition_on_return, "
                + "late_days, fine_amount, notes) VALUES(?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setInt(1, record.getBorrowDetailId());
            setIntOrNull(ps, 2, record.getReturnedBy());
            ps.setString(3, record.getConditionOnReturn() == null ? "GOOD" : record.getConditionOnReturn());
            ps.setInt(4, record.getLateDays());
            ps.setBigDecimal(5, record.getFineAmount() == null ? BigDecimal.ZERO : record.getFineAmount());
            setStringOrNull(ps, 6, record.getNotes());
            ps.executeUpdate();
            int id = generatedId(ps);
            record.setId(id);
            return id;
        } catch (SQLException e) {
            throw new AppException("Loi them phieu tra: " + e.getMessage(), e);
        }
    }

    public boolean update(ReturnRecord record) {
        String sql = "UPDATE return_records SET condition_on_return = ?, late_days = ?, fine_amount = ?, notes = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, record.getConditionOnReturn());
            ps.setInt(2, record.getLateDays());
            ps.setBigDecimal(3, record.getFineAmount());
            setStringOrNull(ps, 4, record.getNotes());
            ps.setInt(5, record.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat phieu tra: " + e.getMessage(), e);
        }
    }

    static ReturnRecord mapRow(ResultSet rs) throws SQLException {
        ReturnRecord r = new ReturnRecord();
        r.setId(rs.getInt("id"));
        r.setBorrowDetailId(rs.getInt("borrow_detail_id"));
        r.setReturnedBy(nullableInt(rs, "returned_by"));
        r.setReturnDate(toLocalDateTime(rs.getTimestamp("return_date")));
        r.setConditionOnReturn(rs.getString("condition_on_return"));
        r.setLateDays(rs.getInt("late_days"));
        r.setFineAmount(rs.getBigDecimal("fine_amount"));
        r.setNotes(rs.getString("notes"));
        r.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        return r;
    }
}
