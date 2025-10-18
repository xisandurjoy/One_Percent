package com.onepercent.one_percent.models;

import java.util.prefs.Preferences;

public final class Prefs {
    private static final Preferences P = Preferences.userRoot().node("one_percent_app");

    private static String g(String k, String d){ return P.get(k, d); }
    private static void s(String k, String v){ if(v==null) v=""; P.put(k, v); }
    private static int gi(String k, int d){ return P.getInt(k, d); }
    private static void si(String k, int v){ P.putInt(k, v); }
    private static boolean gb(String k, boolean d){ return P.getBoolean(k, d); }
    private static void sb(String k, boolean v){ P.putBoolean(k, v); }

    // ---------- General ----------
    public static String orgName(){ return g("org_name", "One Percent Ltd."); }
    public static void orgName(String v){ s("org_name", v); }

    public static String currency(){ return g("currency", "BDT"); }
    public static void currency(String v){ s("currency", v); }

    public static String language(){ return g("language", "en"); }
    public static void language(String v){ s("language", v); }

    // ---------- Appearance ----------
    public static String theme(){ return g("theme", "Light"); }
    public static void theme(String v){ s("theme", v); }

    public static int fontSize(){ return gi("font_size", 14); }
    public static void fontSize(int v){ si("font_size", v); }

    public static boolean compactMode(){ return gb("compact_mode", false); }
    public static void compactMode(boolean v){ sb("compact_mode", v); }

    // ---------- DB ----------
    public static String dbHost(){ return g("db_host", "localhost"); }
    public static void dbHost(String v){ s("db_host", v); }

    public static String dbName(){ return g("db_name", "one_percent"); }
    public static void dbName(String v){ s("db_name", v); }

    public static String dbUser(){ return g("db_user", "root"); }
    public static void dbUser(String v){ s("db_user", v); }

    public static String dbPass(){ return g("db_pass", ""); }
    public static void dbPass(String v){ s("db_pass", v); }

    // ---------- SMTP / Email ----------
    public static String smtpHost(){ return g("smtp_host", ""); }
    public static int smtpPort(){ return gi("smtp_port", 587); }
    public static String smtpUser(){ return g("smtp_user", ""); }
    public static String smtpPass(){ return g("smtp_pass", ""); }
    public static String backupEmail(){ return g("backup_email", ""); }

    public static void smtp(String host, int port, String user, String pass, String backupTo){
        s("smtp_host", host);
        si("smtp_port", port);
        s("smtp_user", user);
        s("smtp_pass", pass);
        if (backupTo!=null) s("backup_email", backupTo);
    }
    public static void backupEmail(String v){ s("backup_email", v); }

    // ---------- Backup ----------
    public static String backupFolder(){ return g("backup_folder", ""); }
    public static void backupFolder(String v){ s("backup_folder", v); }
}
