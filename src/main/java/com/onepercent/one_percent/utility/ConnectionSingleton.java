package com.onepercent.one_percent.utility;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionSingleton {

    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "248888";
    private static final String DB_NAME = "one_percent";

    // MySQL 8 friendly URL params
    // - useUnicode & UTF-8 to handle Bangla/emoji
    // - serverTimezone=UTC (or Asia/Dhaka) to avoid timezone errors
    // - useSSL=false & allowPublicKeyRetrieval=true for local dev convenience
    private static final String DB_URL =
            "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME
                    + "?useUnicode=true"
                    + "&characterEncoding=UTF-8"
                    + "&serverTimezone=UTC"
                    + "&useSSL=false"
                    + "&allowPublicKeyRetrieval=true";

    // Lazy-loaded singleton instance
    private static volatile ConnectionSingleton instance;
    private static volatile Connection connection;

    private ConnectionSingleton() { /* prevent external */ }

    public static ConnectionSingleton getInstance() {
        if (instance == null) {
            synchronized (ConnectionSingleton.class) {
                if (instance == null) instance = new ConnectionSingleton();
            }
        }
        return instance;
    }

    /** Get a live Connection. Reconnects if null/closed/invalid. */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed() || !connection.isValid(2)) {
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            }
            return connection;
        } catch (SQLException e) {
            // Bubble up as unchecked so caller can handle (e.g., show alert / disable DB features)
            throw new IllegalStateException("Cannot obtain MySQL connection: " + e.getMessage(), e);
        }
    }

    /** Close the current connection quietly (optional, on app shutdown). */
    public void closeQuietly() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException ignored) {}
    }
    // package com.onepercent.one_percent.utility;

    public static synchronized void reset() {
        try {
            if (connection != null && !connection.isClosed()) {
                try { connection.close(); } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
        connection = null; // পরের বার getConnection() নতুন কনফিগে তৈরি হবে
    }

}
