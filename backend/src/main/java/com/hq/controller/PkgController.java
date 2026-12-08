package com.hq.controller;

import com.alibaba.fastjson.JSON;
import com.hq.service.PkgService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/** 套餐控制器：列表 + 详情（明细对比表） */
@Controller
@CrossOrigin
@RequestMapping("/pkg")
public class PkgController {
    @Autowired PkgService pkgService;

    // 套餐列表（含优惠额和折扣）
    @ResponseBody
    @RequestMapping("/list")
    String list() {
        return JSON.toJSONString(pkgService.list());
    }

    // 套餐详情：含逐项明细
    @ResponseBody
    @RequestMapping("/detail")
    String detail(@RequestParam("id") int id) {
        return JSON.toJSONString(pkgService.detail(id));
    }
}
