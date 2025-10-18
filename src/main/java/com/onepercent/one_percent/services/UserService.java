package com.onepercent.one_percent.services;

import com.onepercent.one_percent.models.User;
import com.onepercent.one_percent.utility.BaseService;
import com.onepercent.one_percent.services.MailService;

import java.sql.*;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.Random;

public class UserService extends BaseService {
    public Optional<User> authenticateFlexible(String emailOrPhone, String plainPassword, String expectedRoleOrNull) {
        String sql = """
        SELECT id,name,email,password,user_type,phone,company,address,dept,profile_image_path
        FROM users
        WHERE (email=? OR phone=?) AND password=?  -- MVP: plain
        LIMIT 1
    """;
        try (var c=getConnection(); var ps=c.prepareStatement(sql)) {
            ps.setString(1, emailOrPhone);
            ps.setString(2, emailOrPhone);
            ps.setString(3, plainPassword);
            try (var rs=ps.executeQuery()){
                if (rs.next()){
                    User u = map(rs);
                    if (expectedRoleOrNull==null
                            || expectedRoleOrNull.isBlank()
                            || expectedRoleOrNull.equalsIgnoreCase(u.getUserType())) {
                        return Optional.of(u);
                    }
                }
            }
        } catch (Exception ex){ ex.printStackTrace(); }
        return Optional.empty();
    }

    public Optional<Integer> findEmployeeIdByUserId(int userId){
        final String sql = "SELECT id FROM employees WHERE user_id=? LIMIT 1";
        try (var c = getConnection(); var ps = c.prepareStatement(sql)){
            ps.setInt(1, userId);
            try (var rs = ps.executeQuery()){
                if (rs.next()) return Optional.of(rs.getInt(1));
            }
        } catch (Exception ex){ ex.printStackTrace(); }
        return Optional.empty();
    }

    /* ================= Registration ================= */
    public boolean register(User u) {
        final String INSERT_USER = """
            INSERT INTO users
            (name, email, password, user_type, phone, company, address, dept, profile_image_path)
            VALUES (?,?,?,?,?,?,?,?,?)
        """;

        // employees.email এ UNIQUE index থাকতে হবে
        final String UPSERT_EMP = """
            INSERT INTO employees
                (user_id, name, email, phone, dept, designation, salary, join_date, status, image_path)
            VALUES (?,?,?,?,?, '', 0.0, CURDATE(), 'Active', ?)
            ON DUPLICATE KEY UPDATE
                user_id = VALUES(user_id),
                name    = VALUES(name),
                phone   = VALUES(phone),
                dept    = VALUES(dept),
                status  = 'Active',
                image_path = VALUES(image_path)
        """;

        try (Connection con = getConnection()) {
            con.setAutoCommit(false);

            // 1) users insert
            int newUserId;
            try (PreparedStatement ps = con.prepareStatement(INSERT_USER, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1,  nv(u.getName()));
                ps.setString(2,  nv(u.getEmail()));
                ps.setString(3,  nv(u.getPassword()));     // MVP: plain
                ps.setString(4,  nv(u.getUserType()));     // EMPLOYEE / CLIENT
                ps.setString(5,  nv(u.getPhone()));
                ps.setString(6,  nv(u.getCompany()));
                ps.setString(7,  nv(u.getAddress()));
                ps.setString(8,  nv(u.getDept()));
                ps.setString(9,  nv(u.getProfileImagePath()));

                if (ps.executeUpdate() != 1) { con.rollback(); return false; }
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) { con.rollback(); return false; }
                    newUserId = keys.getInt(1);
                }
            }

            // 2) role = EMPLOYEE হলে employees এ upsert
            if ("EMPLOYEE".equalsIgnoreCase(u.getUserType())) {
                try (PreparedStatement ps = con.prepareStatement(UPSERT_EMP)) {
                    ps.setInt(1,  newUserId);
                    ps.setString(2, nv(u.getName()));
                    ps.setString(3, nv(u.getEmail()));      // <-- UNIQUE key
                    ps.setString(4, nv(u.getPhone()));
                    ps.setString(5, nv(u.getDept()));
                    ps.setString(6, nv(u.getProfileImagePath()));
                    ps.executeUpdate();                      // insert or update
                }
            }

            con.commit();
            return true;

        } catch (SQLIntegrityConstraintViolationException dup) {
            // users.email ডুপ্লিকেট হলে এখানে ধরা পড়বে
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static String nv(String s){ return s==null? "" : s.trim(); }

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
