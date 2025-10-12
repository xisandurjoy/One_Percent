package com.onepercent.one_percent.services;

import com.onepercent.one_percent.models.User;
import com.onepercent.one_percent.utility.BaseService;
import com.onepercent.one_percent.services.MailService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.Random;

public class UserService extends BaseService {

    /* ================= Registration ================= */
    public boolean register(User u) {
        String sql = """
          INSERT INTO users
            (name, email, password, user_type, phone, company, address, dept, profile_image_path)
          VALUES
            (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1,  u.getName());
            ps.setString(2,  u.getEmail());
            ps.setString(3,  u.getPassword());   // (MVP) plain
            ps.setString(4,  u.getUserType());
            ps.setString(5,  u.getPhone());
            ps.setString(6,  u.getCompany());
            ps.setString(7,  u.getAddress());
            ps.setString(8,  u.getDept());
            ps.setString(9,  u.getProfileImagePath());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /* ================= Login ================= */
    public Optional<User> authenticate(String email, String plainPassword, String expectedRoleOrNull) {
        String sql = """
            SELECT id,name,email,password,user_type,phone,company,address,dept,profile_image_path
            FROM users
            WHERE email=? AND password=?   -- (MVP) plain compare
        """;
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, plainPassword);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = map(rs);
                    if (expectedRoleOrNull == null || expectedRoleOrNull.isBlank()
                            || expectedRoleOrNull.equalsIgnoreCase(u.getUserType())) {
                        return Optional.of(u);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    /* ================= Common helpers ================= */
    public Optional<User> findByEmail(String email) {
        String sql = """
            SELECT id,name,email,password,user_type,phone,company,address,dept,profile_image_path
            FROM users WHERE email=? LIMIT 1
        """;
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setUserType(rs.getString("user_type"));
        u.setPhone(rs.getString("phone"));
        u.setCompany(rs.getString("company"));
        u.setAddress(rs.getString("address"));
        u.setDept(rs.getString("dept"));
        u.setProfileImagePath(rs.getString("profile_image_path"));
        return u;
    }

    /* ================= Forgot Password (DB + Gmail) ================= */

    /** 6-digit OTP তৈরি করে DB-তে সেভ + 10 মিনিট expiry; Gmail-এ পাঠায় */
    public Optional<String> createResetCode(String email) {
        String code = genCode(6);
        Timestamp expiresAt = Timestamp.from(java.time.Instant.now().plus(java.time.Duration.ofMinutes(10)));

        String sql = "UPDATE users SET reset_code=?, reset_expires=? WHERE email=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setTimestamp(2, expiresAt);
            ps.setString(3, email);
            if (ps.executeUpdate() != 1) return Optional.empty();
        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }

        String from = System.getProperty("MAIL_FROM", System.getenv("MAIL_FROM"));
        String app  = System.getProperty("MAIL_APP_PASSWORD", System.getenv("MAIL_APP_PASSWORD"));

        MailService mailer = new MailService(from, app);
        boolean sent = mailer.sendOtp(email, code);

        // >>> এই লাইনের comment আনকমেন্ট করলে ডেমোতে UI তে কোড দেখিয়ে এগোতে পারবে:
        // if (!sent) return Optional.of(code); // DEMO fallback (প্রোডাকশনে off রাখো)

        if (!sent) {
            // Controller থেকে mailer.getLastError() পড়ার উপায় না থাকলে,
            // অস্থায়ীভাবে কনসোলে exact কারণ দেখাও:
            System.err.println("MAIL SEND ERROR: " + mailer.getLastError());
            return Optional.empty();
        }
        return Optional.of(code);
    }

    /** OTP + expiry যাচাই */
    public boolean verifyResetCode(String email, String code) {
        String sql = "SELECT reset_code, reset_expires FROM users WHERE email=? LIMIT 1";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String saved = rs.getString("reset_code");
                    Timestamp exp = rs.getTimestamp("reset_expires");
                    boolean notExpired = (exp != null && exp.after(new Timestamp(System.currentTimeMillis())));
                    return saved != null && saved.equals(code) && notExpired;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    /** নতুন পাসওয়ার্ড সেট + OTP ফিল্ড ক্লিয়ার */
    public boolean updatePasswordByEmail(String email, String newPassword) {
        String sql = "UPDATE users SET password=?, reset_code=NULL, reset_expires=NULL WHERE email=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newPassword); // (MVP) plain
            ps.setString(2, email);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /* ================= OTP helper ================= */
    private String genCode(int len) {
        String digits = "0123456789";
        Random r = new Random();
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) sb.append(digits.charAt(r.nextInt(digits.length())));
        return sb.toString();
    }
}
