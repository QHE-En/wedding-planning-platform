package com.hq.controller;

import com.alibaba.fastjson.JSON;
import com.hq.service.GuideService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/** 婚礼筹备流程控制器：把"该订什么"的时间轴数据交给前端 */
@Controller
@CrossOrigin
@RequestMapping("/guide")
public class GuideController {
    @Autowired GuideService guideService;

    // 全部流程步骤
    @ResponseBody
    @RequestMapping("/all")
    String all() {
        return JSON.toJSONString(guideService.all());
    }

    // 按阶段筛选：phase 传 筹备期 / 临近期 / 婚礼当天
    @ResponseBody
    @RequestMapping("/byPhase")
    String byPhase(@RequestParam(value = "phase", required = false, defaultValue = "") String phase) {
        return JSON.toJSONString(guideService.byPhase(phase));
    }
}
