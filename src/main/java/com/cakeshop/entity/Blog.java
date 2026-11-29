package com.cakeshop.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** A knowledge article (category KNOWLEDGE) or a team story (category TEAM). Content is plain text. */
public class Blog {
    public static final String KNOWLEDGE = "KNOWLEDGE";
    public static final String TEAM = "TEAM";

    private Integer blogId;
    private Integer adminId;
    private String title;
    private String content;
    private String cover; // reserved, not used yet
    private String category;
    private Integer status; // 1 published, 0 hidden
    private LocalDateTime createTime;

    public String getCreateTimeText() {
        return createTime == null ? "" : createTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    /** First ~160 characters, for list pages. */
    public String getSummary() {
        if (content == null) {
            return "";
        }
        String flat = content.replaceAll("\\s+", " ").trim();
        return flat.length() <= 160 ? flat : flat.substring(0, 160) + "...";
    }

    public Integer getBlogId() { return blogId; }
    public void setBlogId(Integer blogId) { this.blogId = blogId; }
    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getCover() { return cover; }
    public void setCover(String cover) { this.cover = cover; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
