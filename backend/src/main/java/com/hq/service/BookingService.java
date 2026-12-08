package com.hq.service;

import com.hq.entity.Booking;

import java.util.List;
import java.util.Map;

/** 邀约业务接口 */
public interface BookingService {
    // 发起邀约：ok / occupied 占用 / rest 休息日 / overlap 项目内重叠 / stopped 商家停用
    // duplicate 重复 / noauth / wrongstatus / notfound
    String invite(int projectId, String mid, String weddingDate, String timeSlot,
                  String startSlot, String endSlot, double expectPrice, String message, String operator);

    // 我的邀约
    List<Booking> myList(String account);

    // 商家收到的邀约
    List<Booking> byMid(String mid);

    // 全部邀约（管理员）
    List<Booking> allList();

    // 项目详情的邀约列表
    List<Map<String, Object>> byProject(int projectId);

    // 商家接受邀约：档期正式占用、项目流转筹备中、通知用户
    String accept(int id, String operatorMid);

    // 商家拒绝邀约：写理由、释放档期、通知用户
    String reject(int id, String operatorMid, String reason);

    // 用户取消未处理的邀约：释放档期
    String cancel(int id, String operator);

    // 超时自动处理：扫描过期锁定、作废旧约
    List<Integer> expire();
}
