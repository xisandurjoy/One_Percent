package com.onepercent.one_percent.services;

import com.onepercent.one_percent.utility.BaseService;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Services extends BaseService {

    /** generic activity log -> activities(entity_type,entity_id,action,details,created_at) */
    public void log(String entityType, int entityId, String action, String details) {
        final String sql = "INSERT INTO activities (entity_type, entity_id, action, details) VALUES (?,?,?,?)";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, entityType);
            ps.setInt(2, entityId);
            ps.setString(3, action);
            ps.setString(4, details == null ? "" : details);
            ps.executeUpdate();
        } catch (SQLException ignore) { ignore.printStackTrace(); }
    }

    /** last N activities for a project (entity_type='PROJECT') */
    public List<String> recentForProject(int projectId, int limit) {
        final String sql = """
            SELECT DATE_FORMAT(created_at, '%Y-%m-%d %H:%i') AS ts, action, details
            FROM activities
            WHERE entity_type='PROJECT' AND entity_id=?
            ORDER BY created_at DESC
            LIMIT ?
        """;
        List<String> out = new ArrayList<>();
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setInt(2, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add("[" + rs.getString("ts") + "] "
                            + rs.getString("action") + " — " + rs.getString("details"));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return out;
    }
}
