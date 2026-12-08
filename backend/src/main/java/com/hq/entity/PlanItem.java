package com.hq.entity;

/**
 * 婚礼方案条目：对应 plan_item 表
 * 新人把心仪的服务商加入方案，最终形成自己的婚礼筹备清单和总预算
 */
public class PlanItem {
    private String account;   // 新人账号
    private String mid;       // 收藏的服务商编号
    private String addTime;   // 加入时间

    public PlanItem() {}

    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }
    public String getMid() { return mid; }
    public void setMid(String mid) { this.mid = mid; }
    public String getAddTime() { return addTime; }
    public void setAddTime(String addTime) { this.addTime = addTime; }
}
