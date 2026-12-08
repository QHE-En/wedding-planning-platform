package com.hq.controller;

import com.alibaba.fastjson.JSON;
import com.hq.service.BudgetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/** 预算中心控制器 */
@Controller
@CrossOrigin
@RequestMapping("/budget")
public class BudgetController {
    @Autowired BudgetService budgetService;

    @ResponseBody
    @RequestMapping("/create")
    String create(@RequestParam("projectId") int projectId,
                  @RequestParam("totalAmount") double totalAmount,
                  @RequestParam("operator") String operator) {
        return String.valueOf(budgetService.create(projectId, totalAmount, operator));
    }

    @ResponseBody
    @RequestMapping("/overview")
    String overview(@RequestParam("budgetId") int budgetId,
                    @RequestParam("operator") String operator) {
        return JSON.toJSONString(budgetService.overview(budgetId, operator));
    }

    @ResponseBody
    @RequestMapping("/findByProject")
    String findByProject(@RequestParam("projectId") int projectId) {
        return String.valueOf(budgetService.findBudgetByProject(projectId));
    }

    @ResponseBody
    @RequestMapping("/addItem")
    String addItem(@RequestParam("budgetId") int budgetId, @RequestParam("name") String name,
                   @RequestParam("estimated") double estimated, @RequestParam("operator") String operator) {
        return budgetService.addItem(budgetId, name, estimated, operator);
    }

    @ResponseBody
    @RequestMapping("/updateItem")
    String updateItem(@RequestParam("budgetId") int budgetId, @RequestParam("id") int id,
                      @RequestParam("name") String name, @RequestParam("estimated") double estimated,
                      @RequestParam("operator") String operator) {
        return budgetService.updateItem(budgetId, id, name, estimated, operator);
    }

    @ResponseBody
    @RequestMapping("/deleteItem")
    String deleteItem(@RequestParam("budgetId") int budgetId, @RequestParam("id") int id,
                      @RequestParam("operator") String operator) {
        return budgetService.deleteItem(budgetId, id, operator);
    }

    @ResponseBody
    @RequestMapping("/addExpense")
    String addExpense(@RequestParam("budgetId") int budgetId, @RequestParam("name") String name,
                      @RequestParam("amount") double amount,
                      @RequestParam(value = "payStatus", required = false, defaultValue = "待支付") String payStatus,
                      @RequestParam("operator") String operator) {
        return budgetService.addExpense(budgetId, name, amount, payStatus, operator);
    }

    @ResponseBody
    @RequestMapping("/updateExpense")
    String updateExpense(@RequestParam("budgetId") int budgetId, @RequestParam("id") int id,
                         @RequestParam("name") String name, @RequestParam("amount") double amount,
                         @RequestParam("payStatus") String payStatus,
                         @RequestParam("operator") String operator) {
        return budgetService.updateExpense(budgetId, id, name, amount, payStatus, operator);
    }

    @ResponseBody
    @RequestMapping("/deleteExpense")
    String deleteExpense(@RequestParam("budgetId") int budgetId, @RequestParam("id") int id,
                         @RequestParam("operator") String operator) {
        return budgetService.deleteExpense(budgetId, id, operator);
    }

    @ResponseBody
    @RequestMapping("/updateTotal")
    String updateTotal(@RequestParam("budgetId") int budgetId,
                       @RequestParam("amount") double amount,
                       @RequestParam("operator") String operator) {
        return budgetService.updateTotal(budgetId, amount, operator);
    }
}
