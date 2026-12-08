package com.hq.service;

import java.util.List;
import java.util.Map;

/** 管理员后台业务接口 */
public interface AdminService {
    // 商家审核：pass 已合作 / reject 已驳回
    String auditMerchant(String mid, String result, String operator);
    // 黑名单：加入或移出
    String blacklist(String mid, boolean on, String operator);
    // 删除商家：有未结束业务则停用，无则彻底删除
    String deleteMerchant(String mid, String operator);
    // 新增/修改商家（管理员）
    String saveMerchant(Map<String, Object> fields, String operator);
    // 商家列表（可按状态筛，含全部状态）
    List<Map<String, Object>> merchantList(String status);

    // 分类维护
    List<Map<String, Object>> categories();
    String addCategory(String name, String operator);
    String updateCategory(int id, String name, String operator);
    String deleteCategory(int id, String operator);

    // 用户管理：禁用/解禁
    List<Map<String, Object>> users();
    String disableUser(String account, boolean disable, String operator);

    // 全部项目/邀约/日志
    List<Map<String, Object>> allProjects();
    List<Map<String, Object>> allInvitations();
    List<Map<String, Object>> logs();
}
