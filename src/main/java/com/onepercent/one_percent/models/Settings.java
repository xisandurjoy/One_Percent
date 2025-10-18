package com.onepercent.one_percent.models;

public class Settings {
    private final String host;
    private final String dbName;
    private final String user;
    private final String pass;

    public Settings(String host, String dbName, String user, String pass) {
        this.host = host; this.dbName = dbName; this.user = user; this.pass = pass;
    }

    public String host() { return host; }
    public String dbName() { return dbName; }
    public String user() { return user; }
    public String pass() { return pass; }

    public String jdbcUrl() {
        return "jdbc:mysql://" + host + ":3306/" + dbName
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    }
}
