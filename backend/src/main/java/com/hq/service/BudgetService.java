package com.hq.service;

import java.util.Map;

/** 预算业务接口 */
public interface BudgetService {
    int create(int projectId, double totalAmount, String operator);
    Map<String, Object> overview(int budgetId, String operator);
    int findBudgetByProject(int projectId);

    // 分项增删改（都带 budgetId 做归属校验）
    String addItem(int budgetId, String name, double estimated, String operator);
    String updateItem(int budgetId, int id, String name, double estimated, String operator);
    String deleteItem(int budgetId, int id, String operator);

    // 支出增删改
    String addExpense(int budgetId, String name, double amount, String payStatus, String operator);
    String updateExpense(int budgetId, int id, String name, double amount, String payStatus, String operator);
    String deleteExpense(int budgetId, int id, String operator);

    String updateTotal(int budgetId, double amount, String operator);
}
