package com.hq.mapper;

import com.hq.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 站内消息数据访问接口，SQL 在 NoticeMapper.xml */
@Mapper
public interface NoticeMapper {
    // 发消息：插入一条未读消息
    int add(Notice notice);

    // 查我的消息（最多 50 条，按时间倒序）
    List<Notice> findByAccount(@Param("account") String account);

    // 标记已读：必须带上 account，防止标记别人的消息
    int markRead(@Param("id") int id, @Param("account") String account);

    // 未读条数：前端红点用
    int unreadCount(@Param("account") String account);
}
