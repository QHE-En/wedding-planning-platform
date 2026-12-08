package com.hq.controller;

import com.alibaba.fastjson.JSON;
import com.hq.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 选团队控制器：新人按婚期挑婚礼策划团队
 * 返回风格与大作业一致：JSON 用 fastjson 序列化
 */
@Controller
@CrossOrigin
@RequestMapping("/team")
public class TeamController {
    @Autowired TeamService teamService;

    /** 团队档期全景：某分类某天所有团队的忙闲 / 满档 */
    @ResponseBody
    @RequestMapping("/overview")
    String overview(@RequestParam(value = "category", required = false, defaultValue = "婚礼策划") String category,
                    @RequestParam("weddingDate") String weddingDate) {
        return JSON.toJSONString(teamService.overview(category, weddingDate));
    }

    /** 满档时的同类备选团队（换团队） */
    @ResponseBody
    @RequestMapping("/alternatives")
    String alternatives(@RequestParam(value = "category", required = false, defaultValue = "婚礼策划") String category,
                        @RequestParam("weddingDate") String weddingDate,
                        @RequestParam(value = "excludeMid", required = false, defaultValue = "") String excludeMid) {
        return JSON.toJSONString(teamService.alternatives(category, weddingDate, excludeMid));
    }

    /** 某团队近期可约日期（看其他时段 / 改期） */
    @ResponseBody
    @RequestMapping("/freeDates")
    String freeDates(@RequestParam("mid") String mid,
                     @RequestParam("start") String start,
                     @RequestParam("end") String end) {
        return JSON.toJSONString(teamService.freeDates(mid, start, end));
    }
}
