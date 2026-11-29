package com.cakeshop.entity;

import java.math.BigDecimal;

/** A line of an order. cakeName and unitPrice are snapshots taken when the order was placed. */
public class OrderItem {
    private Integer itemId;
    private Integer orderId;
    private Integer cakeId;
    private String cakeName;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal subtotal;

    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }
    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }
    public Integer getCakeId() { return cakeId; }
    public void setCakeId(Integer cakeId) { this.cakeId = cakeId; }
    public String getCakeName() { return cakeName; }
    public void setCakeName(String cakeName) { this.cakeName = cakeName; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}
