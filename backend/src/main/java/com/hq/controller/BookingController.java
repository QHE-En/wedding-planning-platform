package com.hq.controller;

import com.alibaba.fastjson.JSON;
import com.hq.service.BookingService;
import com.hq.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/** 邀约控制器：发起 / 接单 / 拒绝 / 取消 / 超时清理 */
@Controller
@CrossOrigin
@RequestMapping("/booking")
public class BookingController {
    @Autowired BookingService bookingService;
    @Autowired ScheduleService scheduleService;

    // 发起邀约（带四层校验）
    @ResponseBody
    @RequestMapping("/invite")
    String invite(@RequestParam("projectId") int projectId,
                  @RequestParam("mid") String mid,
                  @RequestParam("weddingDate") String weddingDate,
                  @RequestParam(value = "timeSlot", required = false, defaultValue = "全天") String timeSlot,
                  @RequestParam(value = "startSlot", required = false, defaultValue = "全天") String startSlot,
                  @RequestParam(value = "endSlot", required = false, defaultValue = "全天") String endSlot,
                  @RequestParam(value = "expectPrice", required = false, defaultValue = "0") double expectPrice,
                  @RequestParam(value = "message", required = false, defaultValue = "") String message,
                  @RequestParam("operator") String operator) {
        return bookingService.invite(projectId, mid, weddingDate, timeSlot,
                startSlot, endSlot, expectPrice, message, operator);
    }

    @ResponseBody
    @RequestMapping("/myList")
    String myList(@RequestParam("account") String account) {
        return JSON.toJSONString(bookingService.myList(account));
    }

    @ResponseBody
    @RequestMapping("/byMid")
    String byMid(@RequestParam("mid") String mid) {
        return JSON.toJSONString(bookingService.byMid(mid));
    }

    @ResponseBody
    @RequestMapping("/allList")
    String allList() { return JSON.toJSONString(bookingService.allList()); }

    @ResponseBody
    @RequestMapping("/byProject")
    String byProject(@RequestParam("projectId") int projectId) {
        return JSON.toJSONString(bookingService.byProject(projectId));
    }

    // 商家接受邀约
    @ResponseBody
    @RequestMapping("/accept")
    String accept(@RequestParam("id") int id, @RequestParam("operatorMid") String operatorMid) {
        return bookingService.accept(id, operatorMid);
    }

    // 商家拒绝邀约（必须填理由）
    @ResponseBody
    @RequestMapping("/reject")
    String reject(@RequestParam("id") int id,
                  @RequestParam("operatorMid") String operatorMid,
                  @RequestParam("reason") String reason) {
        return bookingService.reject(id, operatorMid, reason);
    }

    // 用户取消未处理邀约
    @ResponseBody
    @RequestMapping("/cancel")
    String cancel(@RequestParam("id") int id, @RequestParam("operator") String operator) {
        return bookingService.cancel(id, operator);
    }

    // 超时扫描：返回被作废的邀约编号
    @ResponseBody
    @RequestMapping("/expire")
    String expire() { return JSON.toJSONString(bookingService.expire()); }

    // 档期日历（保留原页面入口）
    @ResponseBody
    @RequestMapping("/calendar")
    String calendar(@RequestParam("start") String start,
                    @RequestParam("end") String end,
                    @RequestParam(value = "mid", required = false, defaultValue = "") String mid) {
        return JSON.toJSONString(scheduleService.calendar(start, end, mid));
    }

    // 行程安排表（保留原页面入口，改为查档期表）
    @ResponseBody
    @RequestMapping("/schedule")
    String schedule(@RequestParam("start") String start,
                    @RequestParam("end") String end,
                    @RequestParam(value = "mid", required = false, defaultValue = "") String mid,
                    @RequestParam(value = "account", required = false, defaultValue = "") String account) {
        // 行程表仍从邀约表取，带出商家名；account 筛选在 Service 侧处理
        return JSON.toJSONString(bookingService.allList());
    }
}
