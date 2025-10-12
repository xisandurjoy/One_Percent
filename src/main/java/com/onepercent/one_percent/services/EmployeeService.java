package com.onepercent.one_percent.services;

import com.onepercent.one_percent.models.Employee;
import com.onepercent.one_percent.utility.BaseService;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmployeeService extends BaseService {

    private static String nv(String s) { return s == null ? "" : s; }

    /* ---------- CRUD ---------- */

    public boolean insert(Employee e) {
        final String sql = """
            INSERT INTO employees
            (name, email, phone, dept, designation, salary, join_date, status, image_path)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nv(e.getName()));
            ps.setString(2, nv(e.getEmail()));
            ps.setString(3, nv(e.getPhone()));
            ps.setString(4, nv(e.getDept()));
            ps.setString(5, nv(e.getDesignation()));
            ps.setDouble(6, e.getSalary());
            if (e.getJoinDate() != null) ps.setDate(7, Date.valueOf(e.getJoinDate()));
            else                         ps.setNull(7, Types.DATE);
            ps.setString(8, nv(e.getStatus()));
            ps.setString(9, nv(e.getImagePath()));
            return ps.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException dup) {
            throw new RuntimeException("Duplicate value (likely email). " + dup.getMessage(), dup);
        } catch (SQLException ex) {
            throw new RuntimeException("INSERT ERROR: " + ex.getMessage(), ex);
        }
    }

    public boolean update(Employee e) {
        final String sql = """
            UPDATE employees SET
            name=?, email=?, phone=?, dept=?, designation=?, salary=?, join_date=?, status=?, image_path=?
            WHERE id=?
        """;
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nv(e.getName()));
            ps.setString(2, nv(e.getEmail()));
            ps.setString(3, nv(e.getPhone()));
            ps.setString(4, nv(e.getDept()));
            ps.setString(5, nv(e.getDesignation()));
            ps.setDouble(6, e.getSalary());
            if (e.getJoinDate() != null) ps.setDate(7, Date.valueOf(e.getJoinDate()));
            else                         ps.setNull(7, Types.DATE);
            ps.setString(8, nv(e.getStatus()));
            ps.setString(9, nv(e.getImagePath()));
            ps.setInt(10, e.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new RuntimeException("UPDATE ERROR: " + ex.getMessage(), ex);
        }
    }

    public boolean delete(int id) {
        final String sql = "DELETE FROM employees WHERE id=?";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new RuntimeException("DELETE ERROR: " + ex.getMessage(), ex);
        }
    }

    /* ---------- Query helpers ---------- */

    private Employee map(ResultSet rs) throws SQLException {
        Employee e = new Employee();
        e.setId(rs.getInt("id"));
        e.setName(rs.getString("name"));
        e.setEmail(rs.getString("email"));
        e.setPhone(rs.getString("phone"));
        e.setDept(rs.getString("dept"));
        e.setDesignation(rs.getString("designation"));
        e.setSalary(rs.getDouble("salary"));
        Date d = rs.getDate("join_date");
        e.setJoinDate(d == null ? null : d.toLocalDate());
        e.setStatus(rs.getString("status"));
        e.setImagePath(rs.getString("image_path"));
        return e;
    }

    public List<Employee> listAll() {
        final String sql = "SELECT * FROM employees ORDER BY id DESC";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Employee> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException ex) {
            throw new RuntimeException("LIST ERROR: " + ex.getMessage(), ex);
        }
    }

    public List<Employee> search(String q) {
        final String sql = """
            SELECT * FROM employees
            WHERE name LIKE ? OR email LIKE ? OR phone LIKE ? OR dept LIKE ? OR designation LIKE ? OR status LIKE ?
            ORDER BY id DESC
        """;
        String like = "%" + q + "%";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 6; i++) ps.setString(i, like);
            try (ResultSet rs = ps.executeQuery()) {
                List<Employee> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("SEARCH ERROR: " + ex.getMessage(), ex);
        }
    }

    public boolean emailExists(String email) {
        final String sql = "SELECT 1 FROM employees WHERE email=? LIMIT 1";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException ex) {
            throw new RuntimeException("emailExists ERROR: " + ex.getMessage(), ex);
        }
    }

    public int total() {
        return scalarCount("SELECT COUNT(*) FROM employees");
    }

    public int totalActive() {
        return scalarCount("SELECT COUNT(*) FROM employees WHERE status='Active'");
    }

    public int totalSuspended() {
        return scalarCount("SELECT COUNT(*) FROM employees WHERE status='Suspended'");
    }

    private int scalarCount(String sql) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw new RuntimeException("COUNT ERROR: " + ex.getMessage(), ex);
        }
    }
}
