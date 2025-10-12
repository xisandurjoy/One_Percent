package com.onepercent.one_percent.services;

import com.onepercent.one_percent.models.Client;
import com.onepercent.one_percent.utility.BaseService;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientService extends BaseService {

    private String lastError;
    public String getLastError() { return lastError; }
    private void setError(Exception e) {
        e.printStackTrace();
        lastError = e.getMessage();
    }
    private void clearError() { lastError = null; }

    /* ---------- tiny helper: does a column exist? ---------- */
    private boolean columnExists(Connection con, String table, String column) throws SQLException {
        DatabaseMetaData md = con.getMetaData();
        try (ResultSet rs = md.getColumns(con.getCatalog(), null, table, column)) {
            return rs.next();
        }
    }

    /* ==================== READ: all clients ==================== */
    public List<Client> findAll() {
        clearError();
        String base = "SELECT id,name,email,phone,company,address,status";
        String sqlWithImg = base + ",image_path FROM clients ORDER BY id DESC";
        String sqlNoImg   = base + " FROM clients ORDER BY id DESC";

        List<Client> list = new ArrayList<>();
        try (Connection con = getConnection()) {
            boolean hasImg = columnExists(con, "clients", "image_path");
            try (PreparedStatement ps = con.prepareStatement(hasImg ? sqlWithImg : sqlNoImg);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs, hasImg));
            }
        } catch (Exception e) { setError(e); }
        return list;
    }

    /* ==================== CREATE ==================== */
    public boolean insert(Client c) {
        clearError();
        try (Connection con = getConnection()) {
            boolean hasImg = columnExists(con, "clients", "image_path");
            String sql = hasImg
                    ? "INSERT INTO clients (name,email,phone,company,address,status,image_path) VALUES (?,?,?,?,?,?,?)"
                    : "INSERT INTO clients (name,email,phone,company,address,status) VALUES (?,?,?,?,?,?)";

            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nz(c.getName()));
                ps.setString(2, nz(c.getEmail()).toLowerCase());
                ps.setString(3, nz(c.getPhone()));
                ps.setString(4, nz(c.getCompany()));
                ps.setString(5, nz(c.getAddress()));
                ps.setString(6, nz(c.getStatus(), "Client"));
                if (hasImg) ps.setString(7, emptyToNull(c.getImagePath()));

                int rows = ps.executeUpdate();
                if (rows == 1) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) c.setId(keys.getInt(1));
                    }
                    addActivity(con, c.getId(), "Created client", "system");
                    return true;
                }
            }
        } catch (Exception e) { setError(e); }
        return false;
    }

    /* ==================== UPDATE ==================== */
    public boolean update(Client c) {
        clearError();
        try (Connection con = getConnection()) {
            boolean hasImg = columnExists(con, "clients", "image_path");
            String sql = hasImg
                    ? "UPDATE clients SET name=?,email=?,phone=?,company=?,address=?,status=?,image_path=? WHERE id=?"
                    : "UPDATE clients SET name=?,email=?,phone=?,company=?,address=?,status=? WHERE id=?";

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, nz(c.getName()));
                ps.setString(2, nz(c.getEmail()).toLowerCase());
                ps.setString(3, nz(c.getPhone()));
                ps.setString(4, nz(c.getCompany()));
                ps.setString(5, nz(c.getAddress()));
                ps.setString(6, nz(c.getStatus(), "Client"));
                if (hasImg) { ps.setString(7, emptyToNull(c.getImagePath())); ps.setInt(8, c.getId()); }
                else        { ps.setInt(7, c.getId()); }

                boolean ok = ps.executeUpdate() == 1;
                if (ok) addActivity(con, c.getId(), "Updated client", "system");
                return ok;
            }
        } catch (Exception e) { setError(e); }
        return false;
    }

    /* ==================== DELETE ==================== */
    public boolean delete(int id) {
        clearError();
        String sql = "DELETE FROM clients WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (Exception e) { setError(e); }
        return false;
    }

    /* ==================== Recent activity ==================== */
    public List<String> getRecentActivities(int clientId, int limit) {
        clearError();
        String sql = """
            SELECT DATE_FORMAT(happened_at, '%Y-%m-%d %H:%i') AS ts, message, actor
            FROM client_activity
            WHERE client_id=?
            ORDER BY happened_at DESC
            LIMIT ?
        """;
        List<String> lines = new ArrayList<>();
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            ps.setInt(2, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String ts = rs.getString("ts");
                    String msg = rs.getString("message");
                    String actor = rs.getString("actor");
                    lines.add("[" + ts + "] " + msg + (isBlank(actor) ? "" : " — " + actor));
                }
            }
        } catch (Exception e) { setError(e); }
        return lines;
    }

    /* ==================== Helpers ==================== */
    private Client map(ResultSet rs, boolean hasImg) throws SQLException {
        Client c = new Client();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone"));
        c.setCompany(rs.getString("company"));
        c.setAddress(rs.getString("address"));
        c.setStatus(rs.getString("status"));
        if (hasImg) c.setImagePath(rs.getString("image_path"));
        return c;
    }

    private void addActivity(Connection con, int clientId, String message, String actor) {
        String sql = "INSERT INTO client_activity (client_id, message, actor) VALUES (?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            ps.setString(2, message);
            ps.setString(3, actor);
            ps.executeUpdate();
        } catch (Exception ignored) {}
    }

    private static boolean isBlank(String s){ return s==null || s.trim().isEmpty(); }
    private static String nz(String s){ return s==null? "" : s.trim(); }
    private static String nz(String s, String def){ return isBlank(s) ? def : s.trim(); }
    private static String emptyToNull(String s){ return isBlank(s) ? null : s.trim(); }
}
