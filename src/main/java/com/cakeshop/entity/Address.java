package com.cakeshop.entity;

/** One saved delivery address of a customer (a customer may keep up to 10). */
public class Address {
    private Integer addressId;
    private Integer userId;
    private String receiver;
    private String phone;
    private String detail;
    private Integer isDefault; // 1 = the address preselected at checkout

    public boolean isDefaultAddress() { return isDefault != null && isDefault == 1; }

    /** One line for the order: "Receiver, phone, detail" (at most 254 characters by construction). */
    public String getOneLine() { return receiver + ", " + phone + ", " + detail; }

    public Integer getAddressId() { return addressId; }
    public void setAddressId(Integer addressId) { this.addressId = addressId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getReceiver() { return receiver; }
    public void setReceiver(String receiver) { this.receiver = receiver; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public Integer getIsDefault() { return isDefault; }
    public void setIsDefault(Integer isDefault) { this.isDefault = isDefault; }
}
