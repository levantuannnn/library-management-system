package com.library.dao;

import com.library.exception.AppException;
import com.library.model.SystemSetting;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** DAO bang system_settings. Gia tri cau hinh nghiep vu doc tu day, khong hardcode o Service. */
public class SettingsDao extends BaseDao {

    /** Tra gia tri cua key, null neu khong co. */
    public String get(String key) {
        String sql = "SELECT setting_value FROM system_settings WHERE setting_key = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("setting_value") : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi doc setting " + key + ": " + e.getMessage(), e);
        }
    }

    public Map<String, String> getAll() {
        String sql = "SELECT setting_key, setting_value, description FROM system_settings ORDER BY setting_key";
        Map<String, String> map = new LinkedHashMap<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("setting_key"), rs.getString("setting_value"));
            }
        } catch (SQLException e) {
            throw new AppException("Loi doc settings: " + e.getMessage(), e);
        }
        return map;
    }

    public java.util.List<SystemSetting> findAll() {
        String sql = "SELECT setting_key, setting_value, description FROM system_settings ORDER BY setting_key";
        java.util.List<SystemSetting> list = new java.util.ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new SystemSetting(rs.getString("setting_key"),
                        rs.getString("setting_value"), rs.getString("description")));
            }
        } catch (SQLException e) {
            throw new AppException("Loi doc settings: " + e.getMessage(), e);
        }
        return list;
    }

    /** Cap nhat gia tri (chi key da ton tai). Tra false neu key khong co. */
    public boolean update(String key, String value) {
        String sql = "UPDATE system_settings SET setting_value = ? WHERE setting_key = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            ps.setString(2, key);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat setting " + key + ": " + e.getMessage(), e);
        }
    }

    // ---- Helper kieu du lieu, tra default khi key thieu / sai dinh dang ----

    public int getInt(String key, int defaultValue) {
        String v = get(key);
        if (v == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public BigDecimal getBigDecimal(String key, BigDecimal defaultValue) {
        String v = get(key);
        if (v == null) {
            return defaultValue;
        }
        try {
            return new BigDecimal(v.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String v = get(key);
        if (v == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(v.trim());
    }
}
