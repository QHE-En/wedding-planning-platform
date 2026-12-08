package com.hq.controller;

import com.alibaba.fastjson.JSON;
import com.hq.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/** 站内消息控制器：消息中心页面调用 */
@Controller
@CrossOrigin
@RequestMapping("/notice")
public class NoticeController {
    @Autowired
    NoticeService noticeService;

    // 我的消息列表
    @ResponseBody
    @RequestMapping("/myList")
    String myList(@RequestParam("account") String account) {
        return JSON.toJSONString(noticeService.myNotices(account));
    }

    // 未读数：页面顶部红点
    @ResponseBody
    @RequestMapping("/unreadCount")
    String unreadCount(@RequestParam("account") String account) {
        return noticeService.unreadCount(account) + "";
    }

    // 标记已读：只能标记自己的消息
    @ResponseBody
    @RequestMapping("/markRead")
    String markRead(@RequestParam("id") int id, @RequestParam("account") String account) {
        return noticeService.markRead(id, account);
    }
}
