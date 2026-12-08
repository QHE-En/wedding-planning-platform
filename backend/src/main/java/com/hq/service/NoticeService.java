package com.hq.service;

import com.hq.entity.Notice;

import java.util.List;

/** 站内消息业务接口 */
public interface NoticeService {
    // 发消息（供审批、预约等其他业务模块调用）
    String addNotice(String account, String title, String content);

    // 我的消息列表
    List<Notice> myNotices(String account);

    // 标记消息已读（只能标记自己的）
    String markRead(int id, String account);

    // 未读消息数
    int unreadCount(String account);
}
