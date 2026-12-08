package com.hq.entity;

/** 项目商家：草稿阶段加入的意向商家，此时不占档期 */
public class ProjectMerchant {
    private int id;
    private int projectId;
    private String mid;

    public ProjectMerchant() {}
    public ProjectMerchant(int projectId, String mid) {
        this.projectId = projectId;
        this.mid = mid;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }
    public String getMid() { return mid; }
    public void setMid(String mid) { this.mid = mid; }
}
