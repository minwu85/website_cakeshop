package com.cakeshop.entity;

import java.math.BigDecimal;
import java.util.Date;

public class Cake {
    private Integer cakeId;
    private String cakeCode;
    private String cakeName;
    private Integer typeId;
    private String typeName; // joined from cake_type, read-only
    private BigDecimal price;
    private String size;
    private String ingredients;
    private String allergens;
    private String description;
    private Integer makeHours;
    private Integer storageDays;
    private String storageTip;
    private String image;
    private Integer stock;
    private Integer stockSeen; // stock value shown in the admin form; lets the update keep sales made meanwhile
    private Integer status; // 1 = listed in the shop, 0 = unlisted (hidden from customers)
    private String tag;      // BESTSELLER | NEW | SEASONAL | null: shown as a badge
    private Double avgRating;   // read-only, from the reviews (null = no review yet)
    private Long reviewCount;   // read-only
    private Date createTime;

    /** A listed cake can be bought only while there is stock. */
    public boolean isAvailable() {
        return status != null && status == 1 && stock != null && stock > 0;
    }

    /** Path of the picture below the context path. Uploaded files (UUID names) live in /uploads, demo art in /images/cakes. */
    public String getImageUrl() {
        if (image == null || image.isEmpty()) {
            return null;
        }
        return image.matches("^[0-9a-f-]{36}\\.(jpg|png|gif|webp)$") ? "/uploads/" + image : "/images/cakes/" + image;
    }

    /** Rating rounded to one decimal, e.g. 4.5 (0 when there is no review). */
    public double getRatingRounded() { return avgRating == null ? 0 : Math.round(avgRating * 10) / 10.0; }

    public boolean isHasReviews() { return reviewCount != null && reviewCount > 0; }

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
    public Double getAvgRating() { return avgRating; }
    public void setAvgRating(Double avgRating) { this.avgRating = avgRating; }
    public Long getReviewCount() { return reviewCount; }
    public void setReviewCount(Long reviewCount) { this.reviewCount = reviewCount; }

    public Integer getCakeId() { return cakeId; }
    public void setCakeId(Integer cakeId) { this.cakeId = cakeId; }
    public String getCakeCode() { return cakeCode; }
    public void setCakeCode(String cakeCode) { this.cakeCode = cakeCode; }
    public String getCakeName() { return cakeName; }
    public void setCakeName(String cakeName) { this.cakeName = cakeName; }
    public Integer getTypeId() { return typeId; }
    public void setTypeId(Integer typeId) { this.typeId = typeId; }
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
    public String getIngredients() { return ingredients; }
    public void setIngredients(String ingredients) { this.ingredients = ingredients; }
    public String getAllergens() { return allergens; }
    public void setAllergens(String allergens) { this.allergens = allergens; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getMakeHours() { return makeHours; }
    public void setMakeHours(Integer makeHours) { this.makeHours = makeHours; }
    public Integer getStorageDays() { return storageDays; }
    public void setStorageDays(Integer storageDays) { this.storageDays = storageDays; }
    public String getStorageTip() { return storageTip; }
    public void setStorageTip(String storageTip) { this.storageTip = storageTip; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    public Integer getStockSeen() { return stockSeen; }
    public void setStockSeen(Integer stockSeen) { this.stockSeen = stockSeen; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}
