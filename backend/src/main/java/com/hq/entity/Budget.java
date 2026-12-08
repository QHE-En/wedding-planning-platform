package com.hq.entity;

/** 预算总表实体：一个婚礼项目配套一套预算 */
public class Budget {
    private int id;
    private int projectId;
    private double totalAmount;
    private String createTime;

    public Budget() {}
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
}
