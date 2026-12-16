package com.cakeshop.service;

import com.cakeshop.entity.Message;
import com.cakeshop.entity.MessageThread;
import com.cakeshop.entity.Orders;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.MessageMapper;
import com.cakeshop.mapper.OrderMapper;
import com.cakeshop.util.Page;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Customer &lt;-&gt; shop conversations (1.6.0). A thread belongs to one customer; only that customer and staff can read it.
 * "Unread" is kept per side on the thread, so the menu badges are one cheap count.
 */
@Service
public class MessageService {

    public static final List<String> FILTERS = Arrays.asList("ALL", "UNREAD", "OPEN", "CLOSED");
    public static final int MAX_OPEN_THREADS = 5;
    public static final int MAX_MESSAGES = 200;
    public static final int PAGE_SIZE = 15;

    private final MessageMapper messages;
    private final OrderMapper orders;

    public MessageService(MessageMapper messages, OrderMapper orders) {
        this.messages = messages;
        this.orders = orders;
    }

    // ---------- customer ----------

    @Transactional
    public MessageThread start(Integer userId, String subject, String body, String orderIdText) {
        String s = subject == null ? "" : subject.trim();
        if (s.length() < 3 || s.length() > 80) {
            throw BusinessException.of("err.msg.subject");
        }
        String text = checkBody(body);
        Integer orderId = null;
        if (orderIdText != null && !orderIdText.trim().isEmpty()) {
            try {
                orderId = Integer.valueOf(orderIdText.trim());
            } catch (NumberFormatException e) {
                throw BusinessException.of("err.msg.order");
            }
            Orders o = orders.selectById(orderId);
            if (o == null || !o.getUserId().equals(userId)) { // someone else's order number is treated as "not found"
                throw BusinessException.of("err.msg.order");
            }
        }
        if (messages.countOpenByUser(userId) >= MAX_OPEN_THREADS) {
            throw BusinessException.of("err.msg.tooMany", MAX_OPEN_THREADS);
        }
        MessageThread t = new MessageThread();
        t.setUserId(userId);
        t.setSubject(s);
        t.setOrderId(orderId);
        messages.insertThread(t);
        addFromCustomer(t.getThreadId(), text);
        return t;
    }

    public List<MessageThread> listForUser(Integer userId) {
        return messages.selectByUser(userId);
    }

    public long unreadForCustomer(Integer userId) {
        return messages.countCustomerUnread(userId);
    }

    /** Opens the conversation for its owner (and marks it read), or null if it is missing or not theirs. */
    @Transactional
    public MessageThread openForCustomer(Integer userId, Integer threadId) {
        MessageThread t = ownThread(userId, threadId);
        if (t == null) {
            return null;
        }
        messages.markCustomerRead(threadId);
        t.setMessages(messages.selectMessages(threadId));
        return t;
    }

    @Transactional
    public void replyAsCustomer(Integer userId, Integer threadId, String body) {
        MessageThread t = ownThread(userId, threadId);
        if (t == null) {
            throw BusinessException.of("err.msg.notFound");
        }
        if (!t.isOpen()) {
            throw BusinessException.of("err.msg.closed");
        }
        if (t.getMessageCount() != null && t.getMessageCount() >= MAX_MESSAGES) {
            throw BusinessException.of("err.msg.full");
        }
        addFromCustomer(threadId, checkBody(body));
    }

    // ---------- admin (English-only messages) ----------

    public Page<MessageThread> pageForAdmin(String filter, int requestedPage) {
        String f = filter != null && FILTERS.contains(filter) ? filter : "ALL";
        long total = messages.countAdmin(f);
        int pageNo = Page.clamp(requestedPage, total, PAGE_SIZE);
        return new Page<>(messages.selectAdminPage(f, Page.offset(pageNo, PAGE_SIZE), PAGE_SIZE), pageNo, PAGE_SIZE, total);
    }

    public Map<String, Long> counts() {
        Map<String, Long> out = new HashMap<>();
        Map<String, Object> row = messages.adminCounts();
        out.put("ALL", num(row, "allCount"));
        out.put("UNREAD", num(row, "unread"));
        out.put("OPEN", num(row, "open"));
        out.put("CLOSED", num(row, "closed"));
        return out;
    }

    public long unreadForShop() {
        return messages.countShopUnread();
    }

    /** Opens a thread for staff and marks it read for the shop. */
    @Transactional
    public MessageThread openForAdmin(Integer threadId) {
        MessageThread t = threadId == null ? null : messages.selectThreadById(threadId);
        if (t == null) {
            return null;
        }
        messages.markShopRead(threadId);
        t.setMessages(messages.selectMessages(threadId));
        return t;
    }

    @Transactional
    public void replyAsShop(Integer adminId, Integer threadId, String body) {
        MessageThread t = threadId == null ? null : messages.selectThreadById(threadId);
        if (t == null) {
            throw new BusinessException("Conversation not found.");
        }
        if (!t.isOpen()) {
            throw new BusinessException("This conversation is closed. Reopen it to reply.");
        }
        if (t.getMessageCount() != null && t.getMessageCount() >= MAX_MESSAGES) {
            throw new BusinessException("This conversation is full. Please close it and ask the customer to start a new one.");
        }
        String text = body == null ? "" : body.trim();
        if (text.isEmpty() || text.length() > 1000) {
            throw new BusinessException("The reply must be 1-1000 characters.");
        }
        Message m = new Message();
        m.setThreadId(threadId);
        m.setSender(Message.SHOP);
        m.setAdminId(adminId);
        m.setBody(text);
        messages.insertMessage(m);
        messages.touchByShop(threadId);
        messages.markShopRead(threadId); // the shop has obviously seen what it answered
    }

    @Transactional
    public void close(Integer threadId) {
        changeStatus(threadId, MessageThread.OPEN, MessageThread.CLOSED, "This conversation is already closed.");
    }

    @Transactional
    public void reopen(Integer threadId) {
        changeStatus(threadId, MessageThread.CLOSED, MessageThread.OPEN, "This conversation is already open.");
    }

    // ---------- helpers ----------

    private void changeStatus(Integer threadId, String from, String to, String alreadyText) {
        if (threadId == null || messages.selectThreadById(threadId) == null) {
            throw new BusinessException("Conversation not found.");
        }
        if (messages.moveStatus(threadId, from, to) == 0) {
            throw new BusinessException(alreadyText);
        }
    }

    private MessageThread ownThread(Integer userId, Integer threadId) {
        MessageThread t = threadId == null ? null : messages.selectThreadById(threadId);
        return t == null || !t.getUserId().equals(userId) ? null : t;
    }

    private void addFromCustomer(Integer threadId, String text) {
        Message m = new Message();
        m.setThreadId(threadId);
        m.setSender(Message.CUSTOMER);
        m.setBody(text);
        messages.insertMessage(m);
        messages.touchByCustomer(threadId);
    }

    private static String checkBody(String body) {
        String t = body == null ? "" : body.trim();
        if (t.isEmpty() || t.length() > 1000) {
            throw BusinessException.of("err.msg.body");
        }
        return t;
    }

    private static long num(Map<String, Object> row, String key) {
        Object v = row == null ? null : row.get(key);
        return v instanceof Number ? ((Number) v).longValue() : 0L;
    }
}
