package com.hq.controller;

import com.alibaba.fastjson.JSON;
import com.hq.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 用户控制器：登录 / 注册 / 角色 / 个人中心 / 密码安全
 */
@Controller
@CrossOrigin
@RequestMapping("/user")
public class UserInfoController {
    @Autowired
    UserInfoService userInfoService;

    /** 登录：返回 ok / wrong / locked / failcount */
    @ResponseBody
    @RequestMapping("login")
    String doLogin(@RequestParam("account") String account,
                   @RequestParam("password") String password) {
        return userInfoService.login(account, password);
    }

    @ResponseBody
    @RequestMapping("register")
    String register(@RequestParam("account") String account,
                    @RequestParam("password") String password,
                    @RequestParam("phone") String phone) {
        return userInfoService.register(account, password, phone) + "";
    }

    @ResponseBody
    @RequestMapping("getRole")
    String getRole(@RequestParam("account") String account) {
        String role = userInfoService.getRole(account);
        return role == null ? "couple" : role;
    }

    @ResponseBody
    @RequestMapping("logout")
    String logout() { return "true"; }

    // ===== 个人中心 =====
    @ResponseBody
    @RequestMapping("profile")
    String profile(@RequestParam("account") String account) {
        return JSON.toJSONString(userInfoService.profile(account));
    }

    @ResponseBody
    @RequestMapping("updateProfile")
    String updateProfile(@RequestParam("account") String account,
                         @RequestParam("nickname") String nickname,
                         @RequestParam("phone") String phone) {
        return userInfoService.updateProfile(account, nickname, phone);
    }

    @ResponseBody
    @RequestMapping("changePassword")
    String changePassword(@RequestParam("account") String account,
                          @RequestParam("oldPwd") String oldPwd,
                          @RequestParam("newPwd") String newPwd) {
        return userInfoService.changePassword(account, oldPwd, newPwd);
    }

    @ResponseBody
    @RequestMapping("resetPassword")
    String resetPassword(@RequestParam("account") String account,
                         @RequestParam("phone") String phone,
                         @RequestParam("newPwd") String newPwd) {
        return userInfoService.resetPassword(account, phone, newPwd);
    }
}
