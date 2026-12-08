package com.hq.service;

import com.hq.entity.Budget;
import com.hq.entity.BudgetItem;
import com.hq.entity.Expense;
import com.hq.entity.Notice;
import com.hq.entity.WeddingProject;
import com.hq.mapper.BudgetMapper;
import com.hq.mapper.NoticeMapper;
import com.hq.mapper.WeddingProjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 预算业务实现：分项占比自动算、支出超支高亮预警（不强制阻止）
 * 所有写操作都先校验预算归属人，防止改别人预算
 */
@Service
public class BudgetServiceImpl implements BudgetService {
    @Autowired private BudgetMapper budgetMapper;
    @Autowired private WeddingProjectMapper projectMapper;
    @Autowired private NoticeMapper noticeMapper;

    /** 统一归属校验：预算是否属于该用户 */
    private boolean owns(int budgetId, String operator) {
        return budgetMapper.belongsToUser(budgetId, operator) > 0;
    }

    @Override
    @Transactional
    public int create(int projectId, double totalAmount, String operator) {
        // 项目归属校验
        if (projectMapper.belongsTo(projectId, operator) == 0) return 0;
        // 一个项目只建一套预算
        Budget existed = budgetMapper.findBudgetByProject(projectId);
        if (existed != null) return existed.getId();
        Budget b = new Budget();
        b.setProjectId(projectId);
        b.setTotalAmount(totalAmount);
        budgetMapper.addBudget(b);
        // 回填项目的预算编号
        WeddingProject p = projectMapper.findById(projectId);
        projectMapper.updateDraft(projectId, p.getName(), p.getWeddingDate(), p.getAddress(), b.getId());
        return b.getId();
    }

    @Override
    public Map<String, Object> overview(int budgetId, String operator) {
        Map<String, Object> result = new HashMap<>();
        if (!owns(budgetId, operator)) return result;
        Map<String, Object> o = budgetMapper.overview(budgetId);
        if (o == null) return result;

        double total = ((Number) o.get("totalAmount")).doubleValue();
        double estimated = ((Number) o.get("estimatedSum")).doubleValue();
        double spent = ((Number) o.get("expenseSum")).doubleValue();

        // 分项列表 + 占比（按总预算算）
        List<Map<String, Object>> items = new ArrayList<>();
        for (BudgetItem bi : budgetMapper.findItems(budgetId)) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", bi.getId());
            m.put("name", bi.getName());
            m.put("estimated", bi.getEstimated());
            m.put("pct", total > 0 ? Math.round(bi.getEstimated() / total * 1000) / 10.0 : 0.0);
            items.add(m);
        }

        result.putAll(o);
        result.put("items", items);
        result.put("expenses", budgetMapper.findExpenses(budgetId));
        result.put("estimatedSum", estimated);
        result.put("expenseSum", spent);
        result.put("remain", total - spent);
        // 超支预警：只标记，不强制阻止用户继续操作
        boolean over = spent > total;
        result.put("overBudget", over);
        result.put("overAmount", Math.max(0, spent - total));
        return result;
    }

    @Override
    public int findBudgetByProject(int projectId) {
        Budget b = budgetMapper.findBudgetByProject(projectId);
        return b == null ? 0 : b.getId();
    }

    @Override
    @Transactional
    public String addItem(int budgetId, String name, double estimated, String operator) {
        if (!owns(budgetId, operator)) return "noauth";
        BudgetItem item = new BudgetItem();
        item.setBudgetId(budgetId);
        item.setName(name);
        item.setEstimated(estimated);
        budgetMapper.addItem(item);
        return "true";
    }

    @Override
    @Transactional
    public String updateItem(int budgetId, int id, String name, double estimated, String operator) {
        if (!owns(budgetId, operator)) return "noauth";
        budgetMapper.updateItem(id, name, estimated);
        return "true";
    }

    @Override
    @Transactional
    public String deleteItem(int budgetId, int id, String operator) {
        if (!owns(budgetId, operator)) return "noauth";
        budgetMapper.deleteItem(id);
        return "true";
    }

    @Override
    @Transactional
    public String addExpense(int budgetId, String name, double amount, String payStatus, String operator) {
        if (!owns(budgetId, operator)) return "noauth";
        Expense e = new Expense();
        e.setBudgetId(budgetId);
        e.setName(name);
        e.setAmount(amount);
        e.setPayStatus(payStatus == null ? "待支付" : payStatus);
        budgetMapper.addExpense(e);

        // 超支预警：新增支出后总额超过预算，发站内消息（不阻止保存）
        Budget b = budgetMapper.findBudgetById(budgetId);
        double total = b.getTotalAmount();
        double spent = budgetMapper.sumExpense(budgetId);
        if (spent > total) {
            WeddingProject p = projectMapper.findById(b.getProjectId());
            noticeMapper.add(new Notice(operator, "预算超支提醒",
                    "项目「" + (p == null ? "" : p.getName()) + "」实际支出 ¥" + spent
                            + " 已超过总预算 ¥" + total + "，超出 ¥" + (spent - total)));
        }
        return "true";
    }

    @Override
    @Transactional
    public String updateExpense(int budgetId, int id, String name, double amount,
                                String payStatus, String operator) {
        if (!owns(budgetId, operator)) return "noauth";
        budgetMapper.updateExpense(id, name, amount, payStatus);
        return "true";
    }

    @Override
    @Transactional
    public String deleteExpense(int budgetId, int id, String operator) {
        if (!owns(budgetId, operator)) return "noauth";
        budgetMapper.deleteExpense(id);
        return "true";
    }

    @Override
    @Transactional
    public String updateTotal(int budgetId, double amount, String operator) {
        if (!owns(budgetId, operator)) return "noauth";
        budgetMapper.updateBudgetTotal(budgetId, amount);
        return "true";
    }
}
