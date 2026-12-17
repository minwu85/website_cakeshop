package com.cakeshop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** A discount code. PERCENT takes value % off the cakes; AMOUNT takes value dollars off. */
public class Coupon {
    private static final DateTimeFormatter TEXT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final String PERCENT = "PERCENT";
    public static final String AMOUNT = "AMOUNT";

    private Integer couponId;
    private String code;
    private String kind;
    private BigDecimal value;
    private BigDecimal minOrder;
    private Integer maxUses;
    private Integer usedCount;
    private LocalDateTime startsAt;
    private LocalDateTime expiresAt;
    private Integer active;
    private LocalDateTime createTime;

    public boolean isPercent() { return PERCENT.equals(kind); }
    public boolean isUsable() { return active != null && active == 1; }
    public String getStartsAtText() { return startsAt == null ? "" : startsAt.format(TEXT); }
    public String getExpiresAtText() { return expiresAt == null ? "" : expiresAt.format(TEXT); }

    public Integer getCouponId() { return couponId; }
    public void setCouponId(Integer couponId) { this.couponId = couponId; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }
    public BigDecimal getValue() { return value; }
    public void setValue(BigDecimal value) { this.value = value; }
    public BigDecimal getMinOrder() { return minOrder == null ? BigDecimal.ZERO : minOrder; }
    public void setMinOrder(BigDecimal minOrder) { this.minOrder = minOrder; }
    public Integer getMaxUses() { return maxUses; }
    public void setMaxUses(Integer maxUses) { this.maxUses = maxUses; }
    public Integer getUsedCount() { return usedCount == null ? 0 : usedCount; }
    public void setUsedCount(Integer usedCount) { this.usedCount = usedCount; }
    public LocalDateTime getStartsAt() { return startsAt; }
    public void setStartsAt(LocalDateTime startsAt) { this.startsAt = startsAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    public Integer getActive() { return active; }
    public void setActive(Integer active) { this.active = active; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
