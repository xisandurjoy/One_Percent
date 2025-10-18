package com.onepercent.one_percent.services;

import com.onepercent.one_percent.models.Prefs;
import com.onepercent.one_percent.utility.ConnectionSingleton;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.*;
import javax.mail.internet.*;
import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class BackupService {

    public void sendTestMail(String to) throws Exception {
        sendMail(to, "OnePercent Test Email", "This is a test email from OnePercent.", null);
    }

    public void exportAllAndSend(String to) throws Exception {
        Path work = Files.createTempDirectory("onepercent_backup_");
        Path zip  = work.resolve("backup_" + ts() + ".zip");

        // export all tables -> csv -> zip
        Path csvDir = Files.createDirectory(work.resolve("csv"));
        exportAllTables(csvDir);
        zipDirectory(csvDir, zip);

        // email
        sendMail(to, "OnePercent DB Backup " + ts(), "Backup attached.", zip.toFile());

        // cleanup (best-effort)
        try { Files.deleteIfExists(zip); } catch (Exception ignored) {}
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(csvDir)) {
            for (Path p: ds) Files.deleteIfExists(p);
        } catch (Exception ignored) {}
        try { Files.deleteIfExists(csvDir); } catch (Exception ignored) {}
        try { Files.deleteIfExists(work); } catch (Exception ignored) {}
    }

    // ----------------- helpers -----------------
    private static String ts(){ return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")); }

    private void exportAllTables(Path outDir) throws Exception {
        try (Connection c = ConnectionSingleton.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SHOW TABLES")) {

            while (rs.next()){
                String table = rs.getString(1);
                writeCsv(c, table, outDir.resolve(table + ".csv"));
            }
        }
    }

    private void writeCsv(Connection c, String table, Path file) throws Exception {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM " + table);
             BufferedWriter w = Files.newBufferedWriter(file)) {

            ResultSetMetaData md = rs.getMetaData();
            int n = md.getColumnCount();

            // header
            for (int i=1;i<=n;i++){
                if (i>1) w.write(",");
                w.write(escape(md.getColumnName(i)));
            }
            w.write("\n");

            // rows
            while (rs.next()){
                for (int i=1;i<=n;i++){
                    if (i>1) w.write(",");
                    Object val = rs.getObject(i);
                    w.write(escape(val==null? "" : String.valueOf(val)));
                }
                w.write("\n");
            }
        }
    }

    private static String escape(String s){
        if (s.contains(",") || s.contains("\"") || s.contains("\n")){
            return "\"" + s.replace("\"","\"\"") + "\"";
        }
        return s;
    }

    private static void zipDirectory(Path srcDir, Path zipFile) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipFile))){
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(srcDir)){
                for (Path p: ds){
                    ZipEntry e = new ZipEntry(p.getFileName().toString());
                    zos.putNextEntry(e);
                    Files.copy(p, zos);
                    zos.closeEntry();
                }
            }
        }
    }

    private void sendMail(String to, String subject, String body, File attachment) throws Exception {
        String host = Prefs.smtpHost();
        int port    = Prefs.smtpPort();
        String user = Prefs.smtpUser();
        String pass = Prefs.smtpPass();

        if (host.isEmpty() || user.isEmpty())
            throw new IllegalStateException("SMTP not configured in Settings.");

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, pass);
            }
        });

        MimeMessage msg = new MimeMessage(session);
        msg.setFrom(new InternetAddress(user));
        msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        msg.setSubject(subject);

        if (attachment == null){
            msg.setText(body);
        } else {
            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText(body);

            MimeBodyPart filePart = new MimeBodyPart();
            DataSource source = new FileDataSource(attachment);
            filePart.setDataHandler(new DataHandler(source));
            filePart.setFileName(attachment.getName());

            Multipart mp = new MimeMultipart();
            mp.addBodyPart(textPart);
            mp.addBodyPart(filePart);
            msg.setContent(mp);
        }

        Transport.send(msg);
    }
}
