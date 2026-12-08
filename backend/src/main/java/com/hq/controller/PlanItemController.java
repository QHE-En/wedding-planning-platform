package com.hq.controller;

import com.alibaba.fastjson.JSON;
import com.hq.service.PlanItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/** 婚礼方案控制器 */
@Controller
@CrossOrigin
@RequestMapping("/plan")
public class PlanItemController {
    @Autowired
    PlanItemService planItemService;

    @ResponseBody
    @RequestMapping("/add")
    String add(@RequestParam("account") String account, @RequestParam("mid") String mid) {
        return planItemService.add(account, mid) + "";
    }

    @ResponseBody
    @RequestMapping("/remove")
    String remove(@RequestParam("account") String account, @RequestParam("mid") String mid) {
        return planItemService.remove(account, mid) + "";
    }

    @ResponseBody
    @RequestMapping("/myList")
    String myList(@RequestParam("account") String account) {
        return JSON.toJSONString(planItemService.myList(account));
    }

    @ResponseBody
    @RequestMapping("/mySummary")
    String mySummary(@RequestParam("account") String account) {
        return JSON.toJSONString(planItemService.mySummary(account));
    }
}
