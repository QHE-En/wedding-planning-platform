package com.hq.entity;

/**
 * 婚礼项目实体：对应 wedding_project 表
 * 状态机：draft 草稿 → pending 待商家确认 → preparing 筹备中 → done 已完成 / cancelled 已取消
 * 关键规则：草稿阶段可自由改日期、增减商家，不占档期；一旦发起邀约就不能直接改日期
 */
public class WeddingProject {
    private int id;
    private String account;      // 项目归属人
    private String name;         // 项目名称
    private String weddingDate;  // 婚礼举办日期
    private String address;      // 举办地点
    private int budgetId;        // 绑定的预算方案编号，0 表示未绑定
    private String status;       // draft / pending / preparing / done / cancelled
    private String createTime;

    public WeddingProject() {}

    @Override
    public String toString() {
        return "WeddingProject{id=" + id + ", name='" + name + '\'' +
                ", weddingDate='" + weddingDate + '\'' + ", status='" + status + '\'' + '}';
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getWeddingDate() { return weddingDate; }
    public void setWeddingDate(String weddingDate) { this.weddingDate = weddingDate; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public int getBudgetId() { return budgetId; }
    public void setBudgetId(int budgetId) { this.budgetId = budgetId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
}
