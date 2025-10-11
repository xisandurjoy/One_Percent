package com.onepercent.one_percent.services;

import com.onepercent.one_percent.models.User;
import com.onepercent.one_percent.utility.BaseService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class UserService extends BaseService {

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
            ps.setString(3,  u.getPassword());      // plain (MVP)
            ps.setString(4,  u.getUserType());
            ps.setString(5,  u.getPhone());
            ps.setString(6,  u.getCompany());
            ps.setString(7,  u.getAddress());
            ps.setString(8,  u.getDept());
            ps.setString(9,  u.getProfileImagePath());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            // Duplicate email/username হলে MySQL error code 1062 (SQLState 23000)
            e.printStackTrace();
            return false;
        }
    }
}
