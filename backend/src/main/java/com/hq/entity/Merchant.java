package com.hq.entity;

/**
 * 商家实体类：对应 merchant 表
 * 任务书规定 5 字段：商家编号、名称、价格、图片、状态（全部保留）
 * 方案扩展：category 分类、holidayRate 节假日加价比例、phone 联系电话、intro 简介、address 服务地址
 * status 语义改为方案要求：待审核 / 已合作 / 已驳回 / 停用 / 黑名单
 */
public class Merchant {
    private String mid;       // 商家编号（主键）
    private String name;      // 商家名称
    private double price;     // 基础报价
    private String image;     // 图片（emoji 或 URL）
    private String status;    // 待审核 / 已合作 / 已驳回 / 停用 / 黑名单
    private String category;  // 服务分类
    private int holidayRate;  // 节假日加价比例（%），如 20 表示加价 20%
    private String phone;     // 联系电话
    private String intro;     // 商家简介
    private String address;   // 服务地址

    @Override
    public String toString() {
        return "Merchant{mid='" + mid + "', name='" + name + "', price=" + price +
                ", status='" + status + "', category='" + category + "'}";
    }

    public String getMid() { return mid; }
    public void setMid(String mid) { this.mid = mid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public int getHolidayRate() { return holidayRate; }
    public void setHolidayRate(int holidayRate) { this.holidayRate = holidayRate; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getIntro() { return intro; }
    public void setIntro(String intro) { this.intro = intro; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
