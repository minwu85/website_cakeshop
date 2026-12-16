package com.cakeshop.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Message {
    private static final DateTimeFormatter TEXT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final String CUSTOMER = "CUSTOMER";
    public static final String SHOP = "SHOP";

    private Integer messageId;
    private Integer threadId;
    private String sender;
    private Integer adminId;
    private String body;
    private LocalDateTime createTime;

    public boolean isFromShop() { return SHOP.equals(sender); }
    public String getCreateTimeText() { return createTime == null ? "" : createTime.format(TEXT); }

    public Integer getMessageId() { return messageId; }
    public void setMessageId(Integer messageId) { this.messageId = messageId; }
    public Integer getThreadId() { return threadId; }
    public void setThreadId(Integer threadId) { this.threadId = threadId; }
    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }
    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
