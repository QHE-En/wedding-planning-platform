package com.hq.entity;

/** 预算分项：每个分项的预估金额，占比由 Service 计算 */
public class BudgetItem {
    private int id;
    private int budgetId;
    private String name;
    private double estimated;

    public BudgetItem() {}
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getBudgetId() { return budgetId; }
    public void setBudgetId(int budgetId) { this.budgetId = budgetId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getEstimated() { return estimated; }
    public void setEstimated(double estimated) { this.estimated = estimated; }
}
