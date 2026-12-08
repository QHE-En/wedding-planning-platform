package com.hq.controller;

import com.alibaba.fastjson.JSON;
import com.hq.service.WeddingProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/** 婚礼项目控制器 */
@Controller
@CrossOrigin
@RequestMapping("/project")
public class WeddingProjectController {
    @Autowired WeddingProjectService projectService;

    @ResponseBody
    @RequestMapping("/create")
    String create(@RequestParam("account") String account,
                  @RequestParam("name") String name,
                  @RequestParam("weddingDate") String weddingDate,
                  @RequestParam("address") String address,
                  @RequestParam(value = "budgetId", required = false, defaultValue = "0") int budgetId) {
        return String.valueOf(projectService.create(account, name, weddingDate, address, budgetId));
    }

    @ResponseBody
    @RequestMapping("/myList")
    String myList(@RequestParam("account") String account,
                  @RequestParam(value = "status", required = false, defaultValue = "") String status) {
        return JSON.toJSONString(projectService.myList(account, status));
    }

    @ResponseBody
    @RequestMapping("/all")
    String all() { return JSON.toJSONString(projectService.all()); }

    @ResponseBody
    @RequestMapping("/detail")
    String detail(@RequestParam("id") int id, @RequestParam("account") String account) {
        return JSON.toJSONString(projectService.detail(id, account));
    }

    @ResponseBody
    @RequestMapping("/addMerchant")
    String addMerchant(@RequestParam("projectId") int projectId,
                       @RequestParam("mid") String mid,
                       @RequestParam("operator") String operator) {
        return projectService.addMerchant(projectId, mid, operator);
    }

    @ResponseBody
    @RequestMapping("/removeMerchant")
    String removeMerchant(@RequestParam("projectId") int projectId,
                          @RequestParam("mid") String mid,
                          @RequestParam("operator") String operator) {
        return projectService.removeMerchant(projectId, mid, operator);
    }

    @ResponseBody
    @RequestMapping("/updateDraft")
    String updateDraft(@RequestParam("id") int id,
                       @RequestParam("name") String name,
                       @RequestParam("weddingDate") String weddingDate,
                       @RequestParam("address") String address,
                       @RequestParam(value = "budgetId", required = false, defaultValue = "0") int budgetId,
                       @RequestParam("operator") String operator) {
        return projectService.updateDraft(id, name, weddingDate, address, budgetId, operator);
    }

    @ResponseBody
    @RequestMapping("/finish")
    String finish(@RequestParam("id") int id, @RequestParam("operator") String operator) {
        return projectService.finish(id, operator);
    }

    @ResponseBody
    @RequestMapping("/cancel")
    String cancel(@RequestParam("id") int id, @RequestParam("operator") String operator) {
        return projectService.cancel(id, operator);
    }
}
