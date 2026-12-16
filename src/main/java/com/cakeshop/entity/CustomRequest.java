package com.cakeshop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** A customer's request for a made-to-order cake. Flow: REQUESTED -> QUOTED -> ACCEPTED (an order exists) | DECLINED | CANCELLED. */
public class CustomRequest {
    private static final DateTimeFormatter TEXT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static final String REQUESTED = "REQUESTED";
    public static final String QUOTED = "QUOTED";
    public static final String ACCEPTED = "ACCEPTED";
    public static final String DECLINED = "DECLINED";
    public static final String CANCELLED = "CANCELLED";

    private Integer requestId;
    private String requestNo;
    private Integer userId;
    private String userName; // joined, read-only
    private String occasion;
    private Integer servings;
    private String flavour;
    private String cakeMessage;
    private LocalDateTime neededTime;
    private BigDecimal budget;
    private String notes;
    private String status;
    private BigDecimal quotePrice;
    private String shopNote;
    private Integer orderId;
    private LocalDateTime createTime;

    /** Still waiting for someone: the shop (REQUESTED) or the customer (QUOTED). */
    public boolean isOpen() { return REQUESTED.equals(status) || QUOTED.equals(status); }
    public boolean isQuoted() { return QUOTED.equals(status); }

    public String getNeededTimeText() { return neededTime == null ? "" : neededTime.format(TEXT); }
    public String getCreateTimeText() { return createTime == null ? "" : createTime.format(TEXT); }

    public Integer getRequestId() { return requestId; }
    public void setRequestId(Integer requestId) { this.requestId = requestId; }
    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getOccasion() { return occasion; }
    public void setOccasion(String occasion) { this.occasion = occasion; }
    public Integer getServings() { return servings; }
    public void setServings(Integer servings) { this.servings = servings; }
    public String getFlavour() { return flavour; }
    public void setFlavour(String flavour) { this.flavour = flavour; }
    public String getCakeMessage() { return cakeMessage; }
    public void setCakeMessage(String cakeMessage) { this.cakeMessage = cakeMessage; }
    public LocalDateTime getNeededTime() { return neededTime; }
    public void setNeededTime(LocalDateTime neededTime) { this.neededTime = neededTime; }
    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getQuotePrice() { return quotePrice; }
    public void setQuotePrice(BigDecimal quotePrice) { this.quotePrice = quotePrice; }
    public String getShopNote() { return shopNote; }
    public void setShopNote(String shopNote) { this.shopNote = shopNote; }
    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
