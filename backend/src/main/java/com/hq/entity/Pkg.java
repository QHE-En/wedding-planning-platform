package com.hq.entity;

/**
 * 全包套餐实体：对应 package 表
 * 注意类名用 Pkg 而不是 Package，因为 package 是 Java 关键字，不能做类名
 * originalPrice 是单买合计，packagePrice 是套餐价，两者差额就是优惠
 */
public class Pkg {
    private int id;             // 套餐编号
    private String name;        // 套餐名称
    private String category;    // 档次：经济 / 精选 / 尊享
    private String image;       // 图标（emoji）
    private double originalPrice; // 单买合计价（= 明细 singlePrice 之和）
    private double packagePrice;  // 套餐优惠价
    private String feature;     // 套餐亮点说明
    private String status;      // on 上架 / off 下架

    public Pkg() {}

    @Override
    public String toString() {
        return "Pkg{id=" + id + ", name='" + name + '\'' +
                ", category='" + category + '\'' + ", originalPrice=" + originalPrice +
                ", packagePrice=" + packagePrice + '}';
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    public double getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(double originalPrice) { this.originalPrice = originalPrice; }
    public double getPackagePrice() { return packagePrice; }
    public void setPackagePrice(double packagePrice) { this.packagePrice = packagePrice; }
    public String getFeature() { return feature; }
    public void setFeature(String feature) { this.feature = feature; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
