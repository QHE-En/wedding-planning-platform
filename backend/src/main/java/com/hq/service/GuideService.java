package com.hq.service;

import com.hq.entity.Guide;

import java.util.List;

/** 婚礼筹备流程业务接口 */
public interface GuideService {
    // 全部步骤
    List<Guide> all();

    // 按阶段筛选：空字符串表示全部
    List<Guide> byPhase(String phase);
}
