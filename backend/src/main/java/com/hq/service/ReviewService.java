package com.hq.service;

import com.hq.entity.Review;

import java.util.List;
import java.util.Map;

/** 评价业务接口 */
public interface ReviewService {
    // 发表评价：ok / invalid 分数越界 / duplicate 已评价过
    String add(String account, String mid, int score, String comment);

    // 某服务商的评价列表
    List<Review> listByMid(String mid);

    // 我写过的评价
    List<Review> myList(String account);

    // 某服务商的评分概览：平均分 + 条数
    Map<String, Object> stats(String mid);
}
