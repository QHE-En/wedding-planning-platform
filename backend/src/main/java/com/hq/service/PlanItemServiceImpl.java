package com.hq.service;

import com.hq.entity.Merchant;
import com.hq.mapper.PlanItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 婚礼方案业务实现 */
@Service
public class PlanItemServiceImpl implements PlanItemService {
    @Autowired
    private PlanItemMapper planItemMapper;

    @Override
    public boolean add(String account, String mid) {
        try {
            // 联合主键冲突会抛异常，这里吃掉异常统一返回 false（已收藏）
            return planItemMapper.add(account, mid) > 0;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean remove(String account, String mid) {
        return planItemMapper.remove(account, mid) > 0;
    }

    @Override
    public List<Merchant> myList(String account) {
        return planItemMapper.findMerchantsByAccount(account);
    }

    /** 方案概览：把条目数和总预算装进 Map，前端一次请求拿全 */
    @Override
    public Map<String, Object> mySummary(String account) {
        Map<String, Object> map = new HashMap<>();
        map.put("count", planItemMapper.count(account));
        Double budget = planItemMapper.totalBudget(account);
        map.put("total", budget == null ? 0 : budget);
        return map;
    }
}
