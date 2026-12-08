package com.hq.service;

import com.hq.entity.WeddingProject;

import java.util.List;
import java.util.Map;

/** 婚礼项目业务接口 */
public interface WeddingProjectService {
    // 创建项目（默认草稿）
    int create(String account, String name, String weddingDate, String address, int budgetId);

    // 我的项目（可按状态筛选）
    List<WeddingProject> myList(String account, String status);

    // 全部项目（管理员）
    List<WeddingProject> all();

    // 项目详情：项目 + 意向商家 + 邀约列表
    Map<String, Object> detail(int id, String account);

    // 草稿阶段：增减意向商家
    String addMerchant(int projectId, String mid, String operator);
    String removeMerchant(int projectId, String mid, String operator);

    // 草稿阶段：修改项目信息（日期/地点/预算）；非草稿返回 wrongstatus
    String updateDraft(int id, String name, String weddingDate, String address,
                       int budgetId, String operator);

    // 项目标记完成 / 取消：都释放全部关联档期
    String finish(int id, String operator);
    String cancel(int id, String operator);
}
