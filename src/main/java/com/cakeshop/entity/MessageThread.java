package com.cakeshop.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** One conversation between a customer and the shop (about an order, a cake or anything else). */
public class MessageThread {
    private static final DateTimeFormatter TEXT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final String OPEN = "OPEN";
    public static final String CLOSED = "CLOSED";

    private Integer threadId;
    private Integer userId;
    private String userName;   // joined
    private String subject;
    private Integer orderId;
    private String orderNo;    // joined
    private String status;
    private Integer customerUnread;
    private Integer shopUnread;
    private Integer messageCount;
    private LocalDateTime lastTime;
    private LocalDateTime createTime;
    private List<Message> messages;

    public boolean isOpen() { return OPEN.equals(status); }
    public boolean isUnreadForCustomer() { return customerUnread != null && customerUnread > 0; }
    public boolean isUnreadForShop() { return shopUnread != null && shopUnread > 0; }
    public String getLastTimeText() { return lastTime == null ? "" : lastTime.format(TEXT); }

    public Integer getThreadId() { return threadId; }
    public void setThreadId(Integer threadId) { this.threadId = threadId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getCustomerUnread() { return customerUnread; }
    public void setCustomerUnread(Integer customerUnread) { this.customerUnread = customerUnread; }
    public Integer getShopUnread() { return shopUnread; }
    public void setShopUnread(Integer shopUnread) { this.shopUnread = shopUnread; }
    public Integer getMessageCount() { return messageCount; }
    public void setMessageCount(Integer messageCount) { this.messageCount = messageCount; }
    public LocalDateTime getLastTime() { return lastTime; }
    public void setLastTime(LocalDateTime lastTime) { this.lastTime = lastTime; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public List<Message> getMessages() { return messages; }
    public void setMessages(List<Message> messages) { this.messages = messages; }
}
