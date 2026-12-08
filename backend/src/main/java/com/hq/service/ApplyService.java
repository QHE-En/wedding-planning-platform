package com.hq.service;

import com.hq.entity.Apply;

import java.util.List;

/**
 * 服务商授权申请的业务接口：只声明方法，实现在 ApplyServiceImpl
 * 返回值统一用字符串，方便控制器直接返回给前端（与大作业风格一致）
 */
public interface ApplyService {
    // 提交申请：ok=成功 / duplicate=账号已存在（正式用户或已申请过）
    String submit(String account, String password, String phone, String company, String category);

    // 查询全部申请：策划师审批列表（无权限时返回空列表）
    List<Apply> findAll(String operator);

    // 查询某个账号的申请进度：pending / approved / rejected / none
    String getStatus(String account);

    // 通过申请：true=成功 / noauth=非策划师 / noapply=申请不存在 / wrongstatus=已处理 / duplicate=账号已存在
    String approve(String account, String operator);

    // 驳回申请：返回值含义同 approve
    String reject(String account, String operator);
}
