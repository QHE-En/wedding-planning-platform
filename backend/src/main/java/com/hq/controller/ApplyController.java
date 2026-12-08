package com.hq.controller;

import com.alibaba.fastjson.JSON;
import com.hq.service.ApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 服务商授权控制器：申请提交 / 进度查询 / 策划师审批
 * 返回风格与项目其他控制器一致：数据用 fastjson 转字符串，状态用普通字符串
 */
@Controller
@CrossOrigin
@RequestMapping("/apply")
public class ApplyController {
    @Autowired
    ApplyService applyService;

    /** 提交服务商授权申请（前端注册页的「服务商授权申请」模式调用） */
    @ResponseBody
    @RequestMapping("/submit")
    String submit(@RequestParam("account") String account,
                  @RequestParam("password") String password,
                  @RequestParam("phone") String phone,
                  @RequestParam("company") String company,
                  @RequestParam("category") String category) {
        return applyService.submit(account, password, phone, company, category);
    }

    /** 查询申请进度：pending 待审批 / approved 已通过 / rejected 已驳回 / none 未申请 */
    @ResponseBody
    @RequestMapping("/status")
    String getStatus(@RequestParam("account") String account) {
        return applyService.getStatus(account);
    }

    /** 审批列表：只有策划师能拿到数据，其他人返回 [] */
    @ResponseBody
    @RequestMapping("/list")
    String list(@RequestParam("operator") String operator) {
        return JSON.toJSONString(applyService.findAll(operator));
    }

    /** 通过申请：operator 必须是 planner，通过后服务商账号立即生效 */
    @ResponseBody
    @RequestMapping("/approve")
    String approve(@RequestParam("account") String account,
                   @RequestParam("operator") String operator) {
        return applyService.approve(account, operator);
    }

    /** 驳回申请：operator 必须是 planner */
    @ResponseBody
    @RequestMapping("/reject")
    String reject(@RequestParam("account") String account,
                  @RequestParam("operator") String operator) {
        return applyService.reject(account, operator);
    }
}
