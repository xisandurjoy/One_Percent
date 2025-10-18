package com.onepercent.one_percent.services;

import com.onepercent.one_percent.models.MonthAmount;
import com.onepercent.one_percent.utility.BaseService;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Lightweight reporting queries:
 * - KPI counts
 * - Monthly revenue (projects.budget by month)
 * - Recent activity lines (from activities)
 *
 * NOTE: কোনো টেবিল/স্কিমা পরিবর্তন লাগে না।
 */
public class ReportService extends BaseService {

    /* ---------- KPI helpers ---------- */

    public int totalProjects() {
        return scalarInt("SELECT COUNT(*) FROM projects");
    }

    public int totalOngoing() {
        return scalarInt("SELECT COUNT(*) FROM projects WHERE status='Ongoing'");
    }

    public int totalCompleted() {
        return scalarInt("SELECT COUNT(*) FROM projects WHERE status='Completed'");
    }

    public double totalContractValue() {
        return scalarDouble("SELECT IFNULL(SUM(budget),0) FROM projects");
    }

    /* ---------- Chart data ---------- */

    /** projects.start_date অনুযায়ী মাসভিত্তিক বাজেট (Revenue) */
    public List<MonthAmount> revenueByMonth() {
        final String sql = """
                SELECT MONTH(start_date) AS m, SUM(budget) AS amt
                FROM projects
                WHERE start_date IS NOT NULL
                GROUP BY MONTH(start_date)
                ORDER BY m
                """;
        List<MonthAmount> out = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(new MonthAmount(rs.getInt("m"), rs.getDouble("amt")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("REPORT revenueByMonth ERROR: " + e.getMessage(), e);
        }
        return out;
    }

    /* ---------- Recent activity (optional, generic) ---------- */

    /** সর্বশেষ N টি activities.details লাইন (entity যাই হোক) */
    public List<String> recentActivitiesAll(int limit) {
        final String sql = """
                SELECT details, created_at
                FROM activities
                ORDER BY created_at DESC
                LIMIT ?
                """;
        List<String> lines = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lines.add("• " + rs.getString("details"));
                }
            }
        } catch (SQLException e) {
            // রিপোর্টে recent না পেলেও পুরো পেজ চলবে—তাই hard-fail করালাম না
            e.printStackTrace();
        }
        return lines;
    }

    /* ---------- scalar helpers ---------- */

    private int scalarInt(String sql) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("scalarInt ERROR: " + e.getMessage(), e);
        }
    }

    private double scalarDouble(String sql) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        } catch (SQLException e) {
            throw new RuntimeException("scalarDouble ERROR: " + e.getMessage(), e);
        }
    }
}
