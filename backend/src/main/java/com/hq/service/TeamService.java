package com.hq.service;

import java.util.List;
import java.util.Map;

/**
 * 选团队业务：新人按婚期挑策划团队，看同类各团队忙闲 / 满档
 *
 * 三个能力：
 *   overview     某分类某天全部团队 + 每队三个时段忙闲 + 是否满档
 *   alternatives 满档时推荐同类其他未满档团队（换团队）
 *   freeDates    某团队近期可约日期（看其他时段）
 */
public interface TeamService {
    /** 某分类某天的团队档期全景 */
    List<Map<String, Object>> overview(String category, String weddingDate);

    /** 满档时的同类备选团队（排除指定团队，按可约时段多、价格低排序） */
    List<Map<String, Object>> alternatives(String category, String weddingDate, String excludeMid);

    /** 某团队在日期区间内的可约日期列表 */
    List<String> freeDates(String mid, String start, String end);
}
