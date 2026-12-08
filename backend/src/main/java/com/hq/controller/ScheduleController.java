package com.hq.controller;

import com.alibaba.fastjson.JSON;
import com.hq.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/** 档期控制器：日历 / 休息日 / 管理员强制释放 */
@Controller
@CrossOrigin
@RequestMapping("/schedule")
public class ScheduleController {
    @Autowired ScheduleService scheduleService;

    @ResponseBody
    @RequestMapping("/calendar")
    String calendar(@RequestParam("start") String start,
                    @RequestParam("end") String end,
                    @RequestParam(value = "mid", required = false, defaultValue = "") String mid) {
        return JSON.toJSONString(scheduleService.calendar(start, end, mid));
    }

    @ResponseBody
    @RequestMapping("/byMid")
    String byMid(@RequestParam("mid") String mid) {
        return JSON.toJSONString(scheduleService.byMid(mid));
    }

    @ResponseBody
    @RequestMapping("/setRest")
    String setRest(@RequestParam("mid") String mid, @RequestParam("date") String date) {
        return scheduleService.setRestDay(mid, date);
    }

    @ResponseBody
    @RequestMapping("/clearRest")
    String clearRest(@RequestParam("mid") String mid, @RequestParam("date") String date) {
        return scheduleService.clearRestDay(mid, date);
    }

    @ResponseBody
    @RequestMapping("/forceRelease")
    String forceRelease(@RequestParam("id") int id, @RequestParam("operator") String operator) {
        return scheduleService.forceRelease(id, operator);
    }

    @ResponseBody
    @RequestMapping("/check")
    String check(@RequestParam("mid") String mid,
                 @RequestParam("date") String date,
                 @RequestParam("timeSlot") String timeSlot,
                 @RequestParam(value = "projectId", required = false, defaultValue = "0") int projectId) {
        return scheduleService.check(mid, date, timeSlot, projectId);
    }
}
