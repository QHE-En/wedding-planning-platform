package com.hq.entity;

/**
 * 预约邀约实体：对应 booking 表（由原预约升级）
 * 归属婚礼项目，商家可接受/拒绝；状态：
 * pending 待确认 / accepted 已接受 / rejected 已拒绝 / cancelled 已取消 / done 已完成
 */
public class Booking {
    private int id;
    private int projectId;      // 归属婚礼项目
    private String account;     // 发起人账号
    private String mid;         // 被邀约商家
    private String weddingDate; // 服务日期
    private String timeSlot;    // 主时段（兼容旧视图）
    private String startSlot;   // 服务开始时段
    private String endSlot;     // 服务结束时段
    private double expectPrice; // 用户期望价格
    private String message;     // 用户备注
    private String status;      // pending/accepted/rejected/cancelled/done
    private String rejectReason;// 商家拒绝理由
    private String createTime;

    public Booking() {}

    @Override
    public String toString() {
        return "Booking{id=" + id + ", projectId=" + projectId + ", mid='" + mid +
                "', weddingDate='" + weddingDate + "', status='" + status + "'}";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }
    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }
    public String getMid() { return mid; }
    public void setMid(String mid) { this.mid = mid; }
    public String getWeddingDate() { return weddingDate; }
    public void setWeddingDate(String weddingDate) { this.weddingDate = weddingDate; }
    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }
    public String getStartSlot() { return startSlot; }
    public void setStartSlot(String startSlot) { this.startSlot = startSlot; }
    public String getEndSlot() { return endSlot; }
    public void setEndSlot(String endSlot) { this.endSlot = endSlot; }
    public double getExpectPrice() { return expectPrice; }
    public void setExpectPrice(double expectPrice) { this.expectPrice = expectPrice; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
}
