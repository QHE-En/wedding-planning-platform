package com.hq.entity;

/** 支出记录：实际支出与支付状态（已支付/待支付/待结算） */
public class Expense {
    private int id;
    private int budgetId;
    private String name;
    private double amount;
    private String payStatus;
    private String createTime;

    public Expense() {}
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getBudgetId() { return budgetId; }
    public void setBudgetId(int budgetId) { this.budgetId = budgetId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getPayStatus() { return payStatus; }
    public void setPayStatus(String payStatus) { this.payStatus = payStatus; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
}
