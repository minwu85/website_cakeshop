package com.cakeshop.entity;

import java.util.Date;

public class Admin {
    public static final String ROLE_SUPER = "SUPER";
    public static final String ROLE_MANAGER = "MANAGER";
    public static final String ROLE_STAFF = "STAFF";
    /** Before 1.5.0 the second role was called NORMAL; it is treated as MANAGER. */
    public static final String ROLE_NORMAL = "NORMAL";

    private Integer adminId;
    private String adminName;
    private String adminPwd;
    private String realName;
    private String sex;
    private Date birthday;
    private String telephone;
    private String email;
    private String pic;
    private String remark;
    private String role;
    private Integer status;
    private Date createTime;

    /** Super admin or manager (or the old NORMAL role): may use the whole shop back office except staff accounts and audit log. */
    public boolean isManagerUp() { return isSuper() || ROLE_MANAGER.equals(role) || ROLE_NORMAL.equals(role); }

    /** Short role name for the admin menu. */
    public String getRoleLabel() { return isSuper() ? "Super admin" : ROLE_STAFF.equals(role) ? "Staff" : "Manager"; }

    public boolean isSuper() { return ROLE_SUPER.equals(role); }

    /** For JSP pages: "super" is a Java keyword and cannot be used as an EL property name (${admin.super} fails). */
    public boolean isSuperAdmin() { return isSuper(); }

    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }
    public String getAdminName() { return adminName; }
    public void setAdminName(String adminName) { this.adminName = adminName; }
    public String getAdminPwd() { return adminPwd; }
    public void setAdminPwd(String adminPwd) { this.adminPwd = adminPwd; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }
    public Date getBirthday() { return birthday; }
    public void setBirthday(Date birthday) { this.birthday = birthday; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPic() { return pic; }
    public void setPic(String pic) { this.pic = pic; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}
