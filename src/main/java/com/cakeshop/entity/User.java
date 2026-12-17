package com.cakeshop.entity;

import java.util.Date;

public class User {
    private Integer userId;
    private String userName;
    private String password;
    private String sex;
    private Date birthday;
    private String telephone;
    private String email;
    private String address;
    private String pic;
    private Integer status;
    private Date createTime;

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }
    public Date getBirthday() { return birthday; }
    public void setBirthday(Date birthday) { this.birthday = birthday; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    private static final java.util.regex.Pattern UPLOAD = java.util.regex.Pattern.compile("^[0-9a-f-]{36}\\.(jpg|png|gif|webp)$");

    /** Address of the profile picture, or null (then the page shows the first letter of the name). */
    public String getAvatarUrl() { return pic != null && UPLOAD.matcher(pic).matches() ? "/uploads/" + pic : null; }

    public String getInitial() { return userName == null || userName.isEmpty() ? "?" : userName.substring(0, 1).toUpperCase(); }

    public String getPic() { return pic; }
    public void setPic(String pic) { this.pic = pic; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}
