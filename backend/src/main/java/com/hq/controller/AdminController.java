package com.hq.controller;

import com.alibaba.fastjson.JSON;
import com.hq.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/** 管理员后台控制器 */
@Controller
@CrossOrigin
@RequestMapping("/admin")
public class AdminController {
    @Autowired AdminService adminService;

    @ResponseBody
    @RequestMapping("/merchants")
    String merchants(@RequestParam(value = "status", required = false, defaultValue = "") String status) {
        return JSON.toJSONString(adminService.merchantList(status));
    }

    @ResponseBody
    @RequestMapping("/audit")
    String audit(@RequestParam("mid") String mid, @RequestParam("result") String result,
                 @RequestParam("operator") String operator) {
        return adminService.auditMerchant(mid, result, operator);
    }

    @ResponseBody
    @RequestMapping("/blacklist")
    String blacklist(@RequestParam("mid") String mid, @RequestParam("on") boolean on,
                     @RequestParam("operator") String operator) {
        return adminService.blacklist(mid, on, operator);
    }

    @ResponseBody
    @RequestMapping("/deleteMerchant")
    String deleteMerchant(@RequestParam("mid") String mid, @RequestParam("operator") String operator) {
        return adminService.deleteMerchant(mid, operator);
    }

    @ResponseBody
    @RequestMapping("/saveMerchant")
    String saveMerchant(@RequestParam("mid") String mid, @RequestParam("name") String name,
                        @RequestParam("price") double price,
                        @RequestParam(value = "image", required = false, defaultValue = "💒") String image,
                        @RequestParam(value = "category", required = false, defaultValue = "婚礼策划") String category,
                        @RequestParam(value = "status", required = false, defaultValue = "待审核") String status,
                        @RequestParam(value = "holidayRate", required = false, defaultValue = "0") int holidayRate,
                        @RequestParam(value = "phone", required = false, defaultValue = "") String phone,
                        @RequestParam(value = "intro", required = false, defaultValue = "") String intro,
                        @RequestParam(value = "address", required = false, defaultValue = "") String address,
                        @RequestParam("operator") String operator) {
        java.util.Map<String, Object> f = new java.util.HashMap<>();
        f.put("mid", mid); f.put("name", name); f.put("price", price); f.put("image", image);
        f.put("category", category); f.put("status", status); f.put("holidayRate", holidayRate);
        f.put("phone", phone); f.put("intro", intro); f.put("address", address);
        return adminService.saveMerchant(f, operator);
    }

    @ResponseBody
    @RequestMapping("/categories")
    String categories() { return JSON.toJSONString(adminService.categories()); }

    @ResponseBody
    @RequestMapping("/addCategory")
    String addCategory(@RequestParam("name") String name, @RequestParam("operator") String operator) {
        return adminService.addCategory(name, operator);
    }

    @ResponseBody
    @RequestMapping("/updateCategory")
    String updateCategory(@RequestParam("id") int id, @RequestParam("name") String name,
                          @RequestParam("operator") String operator) {
        return adminService.updateCategory(id, name, operator);
    }

    @ResponseBody
    @RequestMapping("/deleteCategory")
    String deleteCategory(@RequestParam("id") int id, @RequestParam("operator") String operator) {
        return adminService.deleteCategory(id, operator);
    }

    @ResponseBody
    @RequestMapping("/users")
    String users() { return JSON.toJSONString(adminService.users()); }

    @ResponseBody
    @RequestMapping("/disableUser")
    String disableUser(@RequestParam("account") String account, @RequestParam("disable") boolean disable,
                       @RequestParam("operator") String operator) {
        return adminService.disableUser(account, disable, operator);
    }

    @ResponseBody
    @RequestMapping("/projects")
    String projects() { return JSON.toJSONString(adminService.allProjects()); }

    @ResponseBody
    @RequestMapping("/invitations")
    String invitations() { return JSON.toJSONString(adminService.allInvitations()); }

    @ResponseBody
    @RequestMapping("/logs")
    String logs() { return JSON.toJSONString(adminService.logs()); }
}
