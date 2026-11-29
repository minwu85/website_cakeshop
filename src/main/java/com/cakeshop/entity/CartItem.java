package com.cakeshop.entity;

import java.math.BigDecimal;

/** One line of a customer's cart, joined with the current cake data (price is always the live price). */
public class CartItem {
    private Integer cakeId;
    private Integer quantity;
    private String cakeCode;
    private String cakeName;
    private BigDecimal price;
    private String image;
    private Integer stock;
    private Integer status;
    private Integer makeHours;

    public BigDecimal getSubtotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    /** True when the cake is still listed and there is enough stock for this quantity. */
    public boolean isBuyable() {
        return status != null && status == 1 && stock != null && stock >= quantity;
    }

    public Integer getCakeId() { return cakeId; }
    public void setCakeId(Integer cakeId) { this.cakeId = cakeId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getCakeCode() { return cakeCode; }
    public void setCakeCode(String cakeCode) { this.cakeCode = cakeCode; }
    public String getCakeName() { return cakeName; }
    public void setCakeName(String cakeName) { this.cakeName = cakeName; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Integer getMakeHours() { return makeHours; }
    public void setMakeHours(Integer makeHours) { this.makeHours = makeHours; }
}
