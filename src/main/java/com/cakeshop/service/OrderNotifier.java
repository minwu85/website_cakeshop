package com.cakeshop.service;

import com.cakeshop.entity.Orders;
import com.cakeshop.entity.User;
import com.cakeshop.mapper.UserMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Tells the customer by e-mail when an order is placed or its status changes. The text is bilingual
 * (English, then 中文) because the customer's language is not stored. The mail goes out only AFTER the
 * database transaction has committed, so nobody is told about an order that was rolled back, and no failure
 * here can ever undo or block an order.
 */
@Component
public class OrderNotifier {

    private static final Logger log = LoggerFactory.getLogger(OrderNotifier.class);
    private static final Locale[] LANGUAGES = {Locale.ENGLISH, Locale.CHINESE};

    private final MailService mail;
    private final UserMapper users;
    private final MessageSource messages;

    public OrderNotifier(MailService mail, UserMapper users, MessageSource messages) {
        this.mail = mail;
        this.users = users;
        this.messages = messages;
    }

    public void orderPlaced(Orders order) {
        notifyAfterCommit(order, "PENDING");
    }

    public void statusChanged(Orders order, String newStatus) {
        notifyAfterCommit(order, newStatus);
    }

    private void notifyAfterCommit(Orders order, String status) {
        Runnable job = () -> {
            try {
                send(order, status);
            } catch (RuntimeException e) {
                log.warn("order notification failed for {}: {}", order.getOrderNo(), e.toString());
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    job.run();
                }
            });
        } else {
            job.run();
        }
    }

    private void send(Orders order, String status) {
        User user = order.getUserId() == null ? null : users.selectById(order.getUserId());
        if (user == null || user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            return; // the e-mail address is optional
        }
        StringBuilder subject = new StringBuilder();
        StringBuilder body = new StringBuilder();
        for (Locale lang : LANGUAGES) {
            String statusText = messages.getMessage("status." + status, null, status, lang);
            if (subject.length() > 0) {
                subject.append(" / ");
                body.append("\n\n----------\n\n");
            }
            subject.append(messages.getMessage("mail.order.subject", new Object[] {order.getOrderNo(), statusText}, lang));
            body.append(messages.getMessage("mail.order.body", new Object[] {
                    user.getUserName(), order.getOrderNo(), statusText, money(order.getTotalPrice()),
                    order.getPickupTimeText()}, lang));
        }
        mail.send(user.getEmail().trim(), subject.toString(), body.toString());
    }

    static String money(BigDecimal amount) {
        return "$" + (amount == null ? "0.00" : amount.setScale(2, RoundingMode.HALF_UP).toPlainString());
    }
}
