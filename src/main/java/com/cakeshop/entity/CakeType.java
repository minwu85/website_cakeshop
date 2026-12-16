package com.cakeshop.entity;

public class CakeType {
    private Integer typeId;
    private String typeName;
    private String description;
    private Integer status;

    /** A small picture for the occasion tiles, chosen from the type name (no extra database column needed). */
    public String getEmoji() {
        String n = typeName == null ? "" : typeName.toLowerCase();
        if (n.contains("birthday")) return "\uD83C\uDF82";
        if (n.contains("wedding")) return "\uD83D\uDC8D";
        if (n.contains("chocolate")) return "\uD83C\uDF6B";
        if (n.contains("fruit")) return "\uD83C\uDF53";
        if (n.contains("cheese")) return "\uD83E\uDDC0";
        if (n.contains("cup")) return "\uD83E\uDDC1";
        if (n.contains("season")) return "\uD83C\uDF42";
        if (n.contains("celebr")) return "\uD83C\uDF89";
        return "\uD83C\uDF70";
    }

    public Integer getTypeId() { return typeId; }
    public void setTypeId(Integer typeId) { this.typeId = typeId; }
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
