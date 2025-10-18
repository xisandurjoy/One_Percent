package com.onepercent.one_percent.services;

import com.onepercent.one_percent.models.MonthAmount;
import com.onepercent.one_percent.models.TopProjectRow;
import com.onepercent.one_percent.utility.BaseService;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class DashboardService extends BaseService {

    /* ========== Scalar helpers ========== */
    private long scalarLong(String sql) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (Exception e) {
            throw new RuntimeException("scalarLong: " + e.getMessage(), e);
        }
    }

    private double scalarDouble(String sql) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        } catch (Exception e) {
            throw new RuntimeException("scalarDouble: " + e.getMessage(), e);
        }
    }

    /* ========== KPI numbers ========== */
    public long totalProjects()  { return scalarLong("SELECT COUNT(*) FROM projects"); }
    public long totalClients()   { return scalarLong("SELECT COUNT(*) FROM clients"); }
    public long totalEmployees() { return scalarLong("SELECT COUNT(*) FROM employees"); }

    public double totalContractValue() {
        return scalarDouble("SELECT COALESCE(SUM(budget),0) FROM projects");
    }

    public double monthlySalaryCost() {
        return scalarDouble("SELECT COALESCE(SUM(salary),0) FROM employees");
    }

    public double estimatedProfitSimple() {
        return totalContractValue() - monthlySalaryCost();
    }

    /* ========== Chart data ========== */

    /** মাসভিত্তিক revenue (এই বছরে projects.start_date অনুযায়ী বাজেটের যোগফল) */
    public List<MonthAmount> monthlyRevenueThisYear() {
        int year = LocalDate.now().getYear();
        String sql = """
            SELECT MONTH(start_date) AS m, COALESCE(SUM(budget),0) AS amt
            FROM projects
            WHERE start_date IS NOT NULL AND YEAR(start_date)=?
            GROUP BY m
            ORDER BY m
        """;

        double[] arr = new double[13]; // 1..12
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int m = rs.getInt("m");
                    double v = rs.getDouble("amt");
                    if (m >= 1 && m <= 12) arr[m] = v;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("monthlyRevenueThisYear: " + e.getMessage(), e);
        }

        List<MonthAmount> out = new ArrayList<>();
        for (int m = 1; m <= 12; m++) out.add(new MonthAmount(m, arr[m]));
        return out;
    }

    /** মাসভিত্তিক cost (সরল ভার্সন: প্রতিমাসে SUM(salary) একই) */
    public List<MonthAmount> monthlyCostThisYear() {
        double monthly = monthlySalaryCost();
        List<MonthAmount> out = new ArrayList<>();
        for (int m = 1; m <= 12; m++) out.add(new MonthAmount(m, monthly));
        return out;
    }

    /* ========== Top projects table ========== */
    public List<TopProjectRow> topProjectsByBudget(int limit) {
        String sql = """
            SELECT id, name, COALESCE(budget,0) AS budget
            FROM projects
            ORDER BY budget DESC
            LIMIT ?
        """;
        List<TopProjectRow> list = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TopProjectRow(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getDouble("budget")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("topProjectsByBudget: " + e.getMessage(), e);
        }
        return list;
    }
}
