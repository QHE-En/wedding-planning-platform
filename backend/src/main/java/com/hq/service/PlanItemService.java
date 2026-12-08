package com.hq.service;

import com.hq.entity.Merchant;

import java.util.List;
import java.util.Map;

/** 婚礼方案业务接口 */
public interface PlanItemService {
    // 加入方案：true=成功 / false=已存在或失败
    boolean add(String account, String mid);

    // 从方案移除
    boolean remove(String account, String mid);

    // 我的方案（服务商完整信息）
    List<Merchant> myList(String account);

    // 方案概览：条目数 + 总预算，供婚礼方案页做统计卡
    Map<String, Object> mySummary(String account);
}
