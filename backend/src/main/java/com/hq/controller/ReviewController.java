package com.hq.controller;

import com.alibaba.fastjson.JSON;
import com.hq.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/** 服务评价控制器 */
@Controller
@CrossOrigin
@RequestMapping("/review")
public class ReviewController {
    @Autowired
    ReviewService reviewService;

    @ResponseBody
    @RequestMapping("/add")
    String add(@RequestParam("account") String account,
               @RequestParam("mid") String mid,
               @RequestParam("score") int score,
               @RequestParam(value = "comment", required = false, defaultValue = "") String comment) {
        return reviewService.add(account, mid, score, comment);
    }

    @ResponseBody
    @RequestMapping("/listByMid")
    String listByMid(@RequestParam("mid") String mid) {
        return JSON.toJSONString(reviewService.listByMid(mid));
    }

    @ResponseBody
    @RequestMapping("/myList")
    String myList(@RequestParam("account") String account) {
        return JSON.toJSONString(reviewService.myList(account));
    }

    @ResponseBody
    @RequestMapping("/stats")
    String stats(@RequestParam("mid") String mid) {
        return JSON.toJSONString(reviewService.stats(mid));
    }
}
