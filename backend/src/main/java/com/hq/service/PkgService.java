package com.hq.service;

import com.hq.entity.Pkg;

import java.util.List;
import java.util.Map;

/** 套餐业务接口 */
public interface PkgService {
    // 套餐列表（每项带优惠额和折扣）
    List<Map<String, Object>> list();

    // 套餐详情：套餐信息 + 逐项明细对比表
    // 返回 Map 含 pkg 套餐对象、items 明细列表、saved 省多少、discount 折扣
    Map<String, Object> detail(int id);
}
