package com.hq.controller;

import com.alibaba.fastjson.JSON;
import com.hq.entity.Merchant;
import com.hq.service.MerchantService;
import com.hq.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 婚礼服务商控制器：任务书功能 3~7 全部在此暴露为 HTTP 接口
 * 返回风格：JSON 用 fastjson，布尔用 "true"/"false" 字符串
 * 权限：只有 role=planner（婚礼策划师）可增删改，新人（couple）只读
 */
@Controller
@CrossOrigin
@RequestMapping("/merchant")
public class MerchantController {
    @Autowired
    MerchantService merchantService;
    @Autowired
    UserInfoService userInfoService;

    @ResponseBody
    @RequestMapping("/getAll")
    String getAll() {
        return JSON.toJSONString(merchantService.getAll());
    }

    @ResponseBody
    @RequestMapping("/getById")
    String getById(@RequestParam("mid") String mid) {
        return JSON.toJSONString(merchantService.getById(mid));
    }

    // 组合搜索：名称 + 档期状态 + 服务分类，三条件都可选
    @ResponseBody
    @RequestMapping("/search")
    String search(
            @RequestParam(value = "name", required = false, defaultValue = "") String name,
            @RequestParam(value = "status", required = false, defaultValue = "") String status,
            @RequestParam(value = "category", required = false, defaultValue = "") String category) {
        return JSON.toJSONString(merchantService.search(name, status, category));
    }

    // 分页搜索：前端资源库页面用，返回 list/total/pages/page
    @ResponseBody
    @RequestMapping("/searchPage")
    String searchPage(
            @RequestParam(value = "name", required = false, defaultValue = "") String name,
            @RequestParam(value = "status", required = false, defaultValue = "") String status,
            @RequestParam(value = "category", required = false, defaultValue = "") String category,
            @RequestParam(value = "page", required = false, defaultValue = "1") int page,
            @RequestParam(value = "pageSize", required = false, defaultValue = "6") int pageSize) {
        return JSON.toJSONString(merchantService.searchPage(name, status, category, page, pageSize));
    }

    // 预算总览
    @ResponseBody
    @RequestMapping("/getBudgetStats")
    String getBudgetStats() {
        return JSON.toJSONString(merchantService.getBudgetStats());
    }

    // 按服务分类统计预算（婚礼预算规划页用）
    @ResponseBody
    @RequestMapping("/getCategoryStats")
    String getCategoryStats() {
        return JSON.toJSONString(merchantService.getCategoryStats());
    }

    // 查询所有服务分类，供前端下拉框
    @ResponseBody
    @RequestMapping("/getCategories")
    String getCategories() {
        return JSON.toJSONString(merchantService.getDistinctCategories());
    }

    // 权限校验：只有婚礼策划师可增删改
    private boolean isPlanner(String account) {
        return "planner".equals(userInfoService.getRole(account));
    }

    // 新增商家（任务书功能 3，仅策划师）
    // 返回：true=成功 / duplicate=编号重复 / noauth=无权限
    @ResponseBody
    @RequestMapping("/addMerchant")
    String addMerchant(@RequestParam("mid") String mid,
                       @RequestParam("name") String name,
                       @RequestParam("price") double price,
                       @RequestParam(value = "image", required = false, defaultValue = "") String image,
                       @RequestParam(value = "status", required = false, defaultValue = "可预订") String status,
                       @RequestParam(value = "category", required = false, defaultValue = "婚礼策划") String category,
                       @RequestParam("operator") String operator) {
        if (!isPlanner(operator)) {
            return "noauth";
        }
        Merchant merchant = new Merchant();
        merchant.setMid(mid);
        merchant.setName(name);
        merchant.setPrice(price);
        merchant.setImage(image);
        merchant.setStatus(status);
        merchant.setCategory(category);
        return merchantService.addMerchant(merchant) ? "true" : "duplicate";
    }

    // 修改商家（任务书功能 5，仅策划师）
    @ResponseBody
    @RequestMapping("/updateMerchant")
    String updateMerchant(@RequestParam("mid") String mid,
                          @RequestParam("name") String name,
                          @RequestParam("price") double price,
                          @RequestParam(value = "image", required = false, defaultValue = "") String image,
                          @RequestParam(value = "status", required = false, defaultValue = "可预订") String status,
                          @RequestParam(value = "category", required = false, defaultValue = "婚礼策划") String category,
                          @RequestParam("operator") String operator) {
        if (!isPlanner(operator)) {
            return "noauth";
        }
        Merchant merchant = new Merchant();
        merchant.setMid(mid);
        merchant.setName(name);
        merchant.setPrice(price);
        merchant.setImage(image);
        merchant.setStatus(status);
        merchant.setCategory(category);
        return merchantService.updateMerchant(merchant) + "";
    }

    // 按编号删除商家（任务书功能 4，仅策划师）
    @ResponseBody
    @RequestMapping("/deleteMerchant")
    String deleteMerchant(@RequestParam("mid") String mid,
                          @RequestParam("operator") String operator) {
        if (!isPlanner(operator)) {
            return "noauth";
        }
        return merchantService.deleteMerchant(mid) + "";
    }

    // ===== 服务商自助管理：provider 只能管理自己关联的那条店铺 =====

    /** 我的店铺：返回当前服务商账号关联的店铺信息，供表单回填 */
    @ResponseBody
    @RequestMapping("/myShop")
    String myShop(@RequestParam("operator") String operator) {
        String myMid = userInfoService.getMid(operator);
        if (myMid == null) {
            return JSON.toJSONString(null);
        }
        return JSON.toJSONString(merchantService.getById(myMid));
    }

    /** 更新我的店铺：后端强制校验 mid 必须属于当前账号，且商家改不了审核状态 */
    @ResponseBody
    @RequestMapping("/updateOwn")
    String updateOwn(@RequestParam("mid") String mid,
                     @RequestParam("name") String name,
                     @RequestParam("price") double price,
                     @RequestParam(value = "image", required = false, defaultValue = "") String image,
                     @RequestParam(value = "phone", required = false, defaultValue = "") String phone,
                     @RequestParam(value = "intro", required = false, defaultValue = "") String intro,
                     @RequestParam(value = "address", required = false, defaultValue = "") String address,
                     @RequestParam(value = "holidayRate", required = false, defaultValue = "0") int holidayRate,
                     @RequestParam("operator") String operator) {
        String myMid = userInfoService.getMid(operator);
        if (myMid == null || !myMid.equals(mid)) {
            return "noauth"; // 不是自己的店铺，拒绝修改
        }
        // 只改店铺资料，不动 mid 和 status（审核状态由管理员控制）
        return merchantService.updateOwnShop(mid, name, price, image, phone, intro, address, holidayRate) ? "true" : "false";
    }
}
