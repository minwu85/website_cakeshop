package com.cakeshop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Orders {
    private static final DateTimeFormatter TEXT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Integer orderId;
    private String orderNo;
    private Integer userId;
    private String userName; // joined from user, read-only
    private BigDecimal totalPrice;
    private String orderStatus;
    private String deliveryMethod;
    private String deliveryAddress;
    private LocalDateTime pickupTime; // requested pickup / delivery time
    private String remark;
    private LocalDateTime createTime;
    private List<OrderItem> items;
    private String payStatus; // UNPAID | PAID | REFUNDED, joined from payment (null = no payment row yet)
    private String payMethod; // NONE | MOCK_CARD | PAY_AT_PICKUP | CASH

    public boolean isPaid() { return "PAID".equals(payStatus); }

    /** The customer may still pay while the order is alive and not yet paid. */
    public boolean isPayable() {
        boolean alive = "PENDING".equals(orderStatus) || "ACCEPTED".equals(orderStatus)
                || "PREPARING".equals(orderStatus) || "READY".equals(orderStatus);
        return alive && (payStatus == null || "UNPAID".equals(payStatus));
    }

    public String getPayStatus() { return payStatus; }
    public void setPayStatus(String payStatus) { this.payStatus = payStatus; }
    public String getPayMethod() { return payMethod; }
    public void setPayMethod(String payMethod) { this.payMethod = payMethod; }

    public String getPickupTimeText() { return pickupTime == null ? "" : pickupTime.format(TEXT); }
    public String getCreateTimeText() { return createTime == null ? "" : createTime.format(TEXT); }

    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
    public String getDeliveryMethod() { return deliveryMethod; }
    public void setDeliveryMethod(String deliveryMethod) { this.deliveryMethod = deliveryMethod; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public LocalDateTime getPickupTime() { return pickupTime; }
    public void setPickupTime(LocalDateTime pickupTime) { this.pickupTime = pickupTime; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
}
