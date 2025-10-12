package com.onepercent.one_percent.services;

import com.onepercent.one_percent.utility.BaseService;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ActivityService extends BaseService {

    public void add(String entityType, int entityId, String action, String detail) {
        final String sql = "INSERT INTO activity_log (entity_type, entity_id, action, detail) VALUES (?,?,?,?)";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, entityType);
            ps.setInt(2, entityId);
            ps.setString(3, action);
            ps.setString(4, detail);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Activity add failed: " + ex.getMessage(), ex);
        }
    }

    public List<String> recentForEmployee(int empId, int limit) {
        final String sql = """
            SELECT CONCAT(DATE_FORMAT(created_at,'%Y-%m-%d %H:%i'), ' - ', action, 
                          COALESCE(CONCAT(' (', detail, ')'), '')) AS line
            FROM activity_log
            WHERE entity_type='EMPLOYEE' AND entity_id=?
            ORDER BY id DESC
            LIMIT ?
        """;
        List<String> rows = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) rows.add(rs.getString(1));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Activity recent load failed: " + ex.getMessage(), ex);
        }
        return rows;
    }

    public List<String> recentGlobal(int limit) {
        final String sql = """
            SELECT CONCAT(DATE_FORMAT(created_at,'%Y-%m-%d %H:%i'), ' - ', entity_type, '#', entity_id, ' ', action, 
                          COALESCE(CONCAT(' (', detail, ')'), '')) AS line
            FROM activity_log
            ORDER BY id DESC
            LIMIT ?
        """;
        List<String> rows = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) rows.add(rs.getString(1));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Activity global load failed: " + ex.getMessage(), ex);
        }
        return rows;
    }
}
