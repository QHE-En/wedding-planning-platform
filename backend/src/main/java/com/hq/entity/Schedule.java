package com.hq.entity;

/**
 * 商家档期实体：对应 schedule 表
 * status: free 空闲 / locked 临时锁定 / booked 已预约占用 / rest 休息日
 * lockExpire 临时锁定的到期时间，超时未处理邀约时自动释放
 */
public class Schedule {
    private int id;
    private String mid;
    private String weddingDate;
    private String timeSlot;
    private String status;       // free / locked / booked / rest
    private String lockExpire;
    private int invitationId;

    public Schedule() {}

    @Override
    public String toString() {
        return "Schedule{mid='" + mid + "', date='" + weddingDate +
                "', slot='" + timeSlot + "', status='" + status + "'}";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMid() { return mid; }
    public void setMid(String mid) { this.mid = mid; }
    public String getWeddingDate() { return weddingDate; }
    public void setWeddingDate(String weddingDate) { this.weddingDate = weddingDate; }
    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getLockExpire() { return lockExpire; }
    public void setLockExpire(String lockExpire) { this.lockExpire = lockExpire; }
    public int getInvitationId() { return invitationId; }
    public void setInvitationId(int invitationId) { this.invitationId = invitationId; }
}
