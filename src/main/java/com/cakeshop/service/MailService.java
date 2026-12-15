package com.cakeshop.service;

import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Sends plain-text e-mail through an SMTP server. OFF by default (mail.enabled=false): then the mail is only
 * written to the server log (with the address partly hidden), so the shop works without any mail server.
 * Sending happens on a background thread: a slow or broken mail server can never slow down or break an order.
 */
@Service
public class MailService implements DisposableBean {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);
    /** Deliberately simple; also refuses anything with a line break (header injection). */
    private static final Pattern ADDRESS = Pattern.compile("^[^@\\s<>\",;]+@[^@\\s<>\",;]+\\.[^@\\s<>\",;]+$");

    private final boolean enabled;
    private final String host;
    private final int port;
    private final String username;
    private final String password;
    private final String from;
    private final boolean startTls;
    private final ExecutorService pool = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "mail-sender");
        t.setDaemon(true);
        return t;
    });

    public MailService(@Value("${mail.enabled:false}") boolean enabled,
                       @Value("${mail.host:}") String host,
                       @Value("${mail.port:587}") int port,
                       @Value("${mail.username:}") String username,
                       @Value("${mail.password:}") String password,
                       @Value("${mail.from:}") String from,
                       @Value("${mail.starttls:true}") boolean startTls) {
        this.enabled = enabled;
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
        this.from = from;
        this.startTls = startTls;
        if (enabled && (host.isEmpty() || !isValidAddress(from))) {
            log.warn("mail.enabled=true but mail.host or mail.from is missing/invalid: e-mails will be logged, not sent");
        }
    }

    public static boolean isValidAddress(String address) {
        return address != null && address.length() <= 100 && ADDRESS.matcher(address).matches();
    }

    /** Returns at once. Invalid addresses are ignored (a customer's e-mail is optional anyway). */
    public void send(String to, String subject, String body) {
        if (!isValidAddress(to)) {
            return;
        }
        if (!enabled || host.isEmpty() || !isValidAddress(from)) {
            log.info("[mail off] would send \"{}\" to {}", subject, mask(to));
            return;
        }
        pool.execute(() -> deliver(to, subject, body));
    }

    private void deliver(String to, String subject, String body) {
        try {
            Properties p = new Properties();
            p.put("mail.smtp.host", host);
            p.put("mail.smtp.port", String.valueOf(port));
            p.put("mail.smtp.starttls.enable", String.valueOf(startTls));
            p.put("mail.smtp.connectiontimeout", "10000");
            p.put("mail.smtp.timeout", "10000");
            Session session;
            if (username.isEmpty()) {
                session = Session.getInstance(p);
            } else {
                p.put("mail.smtp.auth", "true");
                session = Session.getInstance(p, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(username, password);
                    }
                });
            }
            MimeMessage m = new MimeMessage(session);
            m.setFrom(new InternetAddress(from));
            m.setRecipient(Message.RecipientType.TO, new InternetAddress(to));
            m.setSubject(subject.replaceAll("[\\r\\n]+", " "), "UTF-8");
            m.setText(body, "UTF-8");
            Transport.send(m);
            log.info("mail sent to {}", mask(to));
        } catch (Exception e) {
            log.warn("mail to {} failed: {}", mask(to), e.toString()); // never log the body or the password
        }
    }

    static String mask(String address) {
        int at = address.indexOf('@');
        return at <= 1 ? "***" + address.substring(Math.max(at, 0)) : address.charAt(0) + "***" + address.substring(at);
    }

    @Override
    public void destroy() {
        pool.shutdown();
    }
}
