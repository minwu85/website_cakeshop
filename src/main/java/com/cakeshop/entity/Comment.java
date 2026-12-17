package com.cakeshop.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Comment {
    private static final DateTimeFormatter TEXT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Integer commentId;
    private Integer userId;
    private Integer cakeId;
    private Integer orderId;
    private Integer rating;
    private String content;
    private Integer status; // 1 visible, 0 hidden by an admin
    private LocalDateTime createTime;
    private String replyText;      // answer from the shop (1.8.0), null = none
    private LocalDateTime replyTime;
    private Integer replyAdminId;
    private String userName; // joined, read-only
    private String cakeName; // joined, read-only

    public boolean isHasReply() { return replyText != null && !replyText.isEmpty(); }
    public String getReplyTimeText() { return replyTime == null ? "" : replyTime.format(TEXT); }
    public String getReplyText() { return replyText; }
    public void setReplyText(String replyText) { this.replyText = replyText; }
    public LocalDateTime getReplyTime() { return replyTime; }
    public void setReplyTime(LocalDateTime replyTime) { this.replyTime = replyTime; }
    public Integer getReplyAdminId() { return replyAdminId; }
    public void setReplyAdminId(Integer replyAdminId) { this.replyAdminId = replyAdminId; }

    public String getCreateTimeText() { return createTime == null ? "" : createTime.format(TEXT); }

    public Integer getCommentId() { return commentId; }
    public void setCommentId(Integer commentId) { this.commentId = commentId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getCakeId() { return cakeId; }
    public void setCakeId(Integer cakeId) { this.cakeId = cakeId; }
    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getCakeName() { return cakeName; }
    public void setCakeName(String cakeName) { this.cakeName = cakeName; }
}
