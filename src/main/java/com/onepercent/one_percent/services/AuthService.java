package com.onepercent.one_percent.services;

import com.onepercent.one_percent.utility.ConnectionSingleton;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthService {

    /** username ভিত্তিক changePassword (admin / general users এর জন্য) */
    public boolean changePassword(String username, String current, String next) throws Exception {
        String sqlSel = "SELECT password FROM users WHERE username=? LIMIT 1";
        String sqlUpd = "UPDATE users SET password=? WHERE username=?";

        try (Connection c = ConnectionSingleton.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlSel)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String cur = rs.getString(1);
                    if (!cur.equals(current)) return false; // wrong password
                } else return false;
            }
        }

        try (Connection c = ConnectionSingleton.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlUpd)) {
            ps.setString(1, next);
            ps.setString(2, username);
            ps.executeUpdate();
            return true;
        }
    }

    /** employee ভিত্তিক changePassword (EmployeeProfileController থেকে কল হয়) */
    public boolean changePasswordForEmployee(int employeeId, String current, String next) throws Exception {
        String sqlSel = "SELECT password FROM users WHERE employee_id=? LIMIT 1";
        String sqlUpd = "UPDATE users SET password=? WHERE employee_id=?";

        try (Connection c = ConnectionSingleton.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlSel)) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String cur = rs.getString(1);
                    if (!cur.equals(current)) return false; // incorrect current password
                } else return false; // user record not found
            }
        }

        try (Connection c = ConnectionSingleton.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlUpd)) {
            ps.setString(1, next);
            ps.setInt(2, employeeId);
            ps.executeUpdate();
            return true;
        }
    }
}