package com.hq.controller;

import com.alibaba.fastjson.JSON;
import com.hq.service.DashboardService;
import com.hq.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/** 数据看板控制器：仅婚礼策划师可取数 */
@Controller
@CrossOrigin
@RequestMapping("/dashboard")
public class DashboardController {
    @Autowired
    DashboardService dashboardService;
    @Autowired
    UserInfoService userInfoService;

    @ResponseBody
    @RequestMapping("/get")
    String get(@RequestParam("operator") String operator) {
        // 后端再做一次权限校验，前端藏入口不算安全措施
        if (!"planner".equals(userInfoService.getRole(operator))) {
            return "{}";
        }
        return JSON.toJSONString(dashboardService.getDashboard());
    }
}
