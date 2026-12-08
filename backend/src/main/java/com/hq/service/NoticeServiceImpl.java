package com.hq.service;

import com.hq.entity.Notice;
import com.hq.mapper.NoticeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/** 站内消息业务实现 */
@Service
public class NoticeServiceImpl implements NoticeService {
    @Autowired
    private NoticeMapper noticeMapper;

    /** 发消息：组装 Notice 对象交给 Mapper 写入 */
    @Override
    public String addNotice(String account, String title, String content) {
        if (account == null || account.trim().isEmpty()) {
            return "fail"; // 没有接收人，不发送
        }
        return noticeMapper.add(new Notice(account, title, content)) > 0 ? "ok" : "fail";
    }

    @Override
    public List<Notice> myNotices(String account) {
        return noticeMapper.findByAccount(account);
    }

    /** 标记已读：Mapper 的 SQL 里带 account 条件，别人标记不了 */
    @Override
    public String markRead(int id, String account) {
        return noticeMapper.markRead(id, account) > 0 ? "true" : "false";
    }

    @Override
    public int unreadCount(String account) {
        return noticeMapper.unreadCount(account);
    }
}
