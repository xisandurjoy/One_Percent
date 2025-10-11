package com.onepercent.one_percent.models;

import com.onepercent.one_percent.others.UserStatus;

public class User {
    // User.java (আগেরটার সাথে যোগ)
    private UserStatus status = UserStatus.ACTIVE;

    public UserStatus getStatus() { return status; }
    public void setStatus(UserStatus status) { this.status = status; }

    private int id;
    private String name;
    private String email;
    private String username;
    private String password;         // plain (MVP)
    private String userType;         // ADMIN / MANAGER / DESIGNER / EMPLOYEE / CLIENT
    private String phone;
    private String company;
    private String address;
    private String dept;
    private String profileImagePath;

    // Getters / Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getDept() { return dept; }
    public void setDept(String dept) { this.dept = dept; }

    public String getProfileImagePath() { return profileImagePath; }
    public void setProfileImagePath(String profileImagePath) { this.profileImagePath = profileImagePath; }
}
