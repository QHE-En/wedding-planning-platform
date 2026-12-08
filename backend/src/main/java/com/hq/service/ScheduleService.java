package com.hq.service;

import com.hq.entity.Schedule;

import java.util.List;
import java.util.Map;

/** 档期业务接口 */
public interface ScheduleService {
    // 四层校验结果：ok / occupied 已占用 / rest 休息日 / stopped 停用或黑名单 / overlap 项目内时段重叠
    String check(String mid, String weddingDate, String timeSlot, int excludeProjectId);

    // 临时锁定档期（发起邀约成功后调用）
    void lock(String mid, String weddingDate, String timeSlot, int invitationId);

    // 邀约接受后正式占用
    void occupy(int invitationId, String mid, String weddingDate, String timeSlot);

    // 释放：按邀约 / 按项目 / 管理员强制
    void releaseByInvitation(int invitationId);
    void releaseByProject(int projectId);
    String forceRelease(int scheduleId, String operator);

    // 商家休息日维护
    String setRestDay(String mid, String weddingDate);
    String clearRestDay(String mid, String weddingDate);

    // 扫描超时锁定并作废对应邀约（返回被作废的邀约编号）
    List<Integer> expireLocks();

    // 日历与商家档期列表
    List<Map<String, Object>> calendar(String start, String end, String mid);
    List<Map<String, Object>> byMid(String mid);
}
