package com.cakeshop.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PointsEntry {
    private static final DateTimeFormatter TEXT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private Integer entryId;
    private Integer userId;
    private Integer orderId;
    private String orderNo; // joined
    private String reason;  // EARN | REDEEM | REFUND
    private Integer delta;
    private LocalDateTime createTime;

    public String getCreateTimeText() { return createTime == null ? "" : createTime.format(TEXT); }

    public Integer getEntryId() { return entryId; }
    public void setEntryId(Integer entryId) { this.entryId = entryId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Integer getDelta() { return delta; }
    public void setDelta(Integer delta) { this.delta = delta; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
