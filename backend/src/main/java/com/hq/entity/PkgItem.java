package com.hq.entity;

/**
 * 套餐明细实体：对应 package_item 表
 * 一条明细 = 套餐里包含的一项服务（如摄影跟拍、司仪主持）
 * singlePrice 是这项单独买的价，前端用它逐行对比套餐价
 */
public class PkgItem {
    private int id;           // 主键
    private int packageId;    // 所属套餐编号
    private String mid;       // 对应的服务商编号
    private String category;  // 服务分类
    private String itemName;  // 服务项目名
    private double singlePrice; // 单独购买的价格

    public PkgItem() {}

    @Override
    public String toString() {
        return "PkgItem{id=" + id + ", packageId=" + packageId +
                ", itemName='" + itemName + '\'' + ", singlePrice=" + singlePrice + '}';
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPackageId() { return packageId; }
    public void setPackageId(int packageId) { this.packageId = packageId; }
    public String getMid() { return mid; }
    public void setMid(String mid) { this.mid = mid; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public double getSinglePrice() { return singlePrice; }
    public void setSinglePrice(double singlePrice) { this.singlePrice = singlePrice; }
}
