package com.onepercent.one_percent.services;

import com.onepercent.one_percent.models.Prefs;
import com.onepercent.one_percent.models.Settings;

import java.sql.Connection;
import java.sql.DriverManager;

public class SettingsService {

    public void testConnection(Settings s) throws Exception {
        try (Connection c = DriverManager.getConnection(s.jdbcUrl(), s.user(), s.pass())) {
            // ok if no exception
        }
    }

    public void save(Settings s){
        Prefs.dbHost(s.host());
        Prefs.dbName(s.dbName());
        Prefs.dbUser(s.user());
        Prefs.dbPass(s.pass());
    }
}
