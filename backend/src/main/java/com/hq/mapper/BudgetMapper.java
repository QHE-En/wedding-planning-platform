package com.hq.mapper;

import com.hq.entity.Budget;
import com.hq.entity.BudgetItem;
import com.hq.entity.Expense;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/** 预算数据访问接口：总表 + 分项 + 支出记录 */
@Mapper
public interface BudgetMapper {
    // ---- 总表 ----
    int addBudget(Budget b);
    Budget findBudgetByProject(@Param("projectId") int projectId);
    Budget findBudgetById(@Param("id") int id);
    int updateBudgetTotal(@Param("id") int id, @Param("amount") double amount);
    int belongsToUser(@Param("budgetId") int budgetId, @Param("account") String account);

    // ---- 分项 ----
    int addItem(BudgetItem item);
    List<BudgetItem> findItems(@Param("budgetId") int budgetId);
    int updateItem(@Param("id") int id, @Param("name") String name, @Param("estimated") double estimated);
    int deleteItem(@Param("id") int id);

    // ---- 支出 ----
    int addExpense(Expense e);
    List<Expense> findExpenses(@Param("budgetId") int budgetId);
    int updateExpense(@Param("id") int id, @Param("name") String name,
                      @Param("amount") double amount, @Param("payStatus") String payStatus);
    int deleteExpense(@Param("id") int id);

    // ---- 统计 ----
    // 分项预估合计
    double sumEstimated(@Param("budgetId") int budgetId);
    // 实际支出合计
    double sumExpense(@Param("budgetId") int budgetId);
    // 预算概览：一条 Map 带出所有统计
    Map<String, Object> overview(@Param("budgetId") int budgetId);
}
