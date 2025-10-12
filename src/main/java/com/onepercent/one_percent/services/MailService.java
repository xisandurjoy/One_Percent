// src/main/java/com/onepercent/one_percent/utility/MailService.java
package com.onepercent.one_percent.services;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class MailService {

    private final String fromEmail;
    private final String appPassword;
    private String lastError = null;

    public MailService(String fromEmail, String appPassword) {
        this.fromEmail = fromEmail;
        this.appPassword = appPassword;
    }

    public String getLastError() { return lastError; }

    public boolean sendOtp(String toEmail, String code) {
        lastError = null;

        // 1) Try STARTTLS on 587
        try {
            Session s = sessionTLS();
            Transport.send(buildMessage(s, toEmail, code));
            return true;
        } catch (Exception first) {
            lastError = "TLS/587 failed: " + first.getMessage();
            first.printStackTrace();
        }

        // 2) Fallback: SSL on 465
        try {
            Session s = sessionSSL();
            Transport.send(buildMessage(s, toEmail, code));
            return true;
        } catch (Exception second) {
            lastError = (lastError == null ? "" : lastError + " | ")
                    + "SSL/465 failed: " + second.getMessage();
            second.printStackTrace();
            return false;
        }
    }

    /* ----------------- sessions & helpers ----------------- */

    private Session sessionTLS() {
        Properties p = new Properties();
        p.put("mail.smtp.auth", "true");
        p.put("mail.smtp.starttls.enable", "true");
        p.put("mail.smtp.host", "smtp.gmail.com");
        p.put("mail.smtp.port", "587");
        p.put("mail.smtp.ssl.protocols", "TLSv1.2");
        p.put("mail.debug", "true");

        return Session.getInstance(p, new Authenticator() {
            @Override protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, appPassword);
            }
        });
    }

    private Session sessionSSL() {
        Properties p = new Properties();
        p.put("mail.smtp.auth", "true");
        p.put("mail.smtp.ssl.enable", "true");
        p.put("mail.smtp.host", "smtp.gmail.com");
        p.put("mail.smtp.port", "465");
        p.put("mail.smtp.ssl.protocols", "TLSv1.2");
        p.put("mail.debug", "true");

        return Session.getInstance(p, new Authenticator() {
            @Override protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, appPassword);
            }
        });
    }

    private Message buildMessage(Session s, String to, String code) throws Exception {
        MimeMessage m = new MimeMessage(s);
        m.setFrom(new InternetAddress(fromEmail, "One Percent", StandardCharsets.UTF_8.name()));
        m.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        m.setSubject("Your One Percent verification code");
        m.setText("""
                Hi,
                
                Your verification code is: %s
                This code expires in 10 minutes.
                
                — One Percent
                """.formatted(code));
        return m;
    }
}
