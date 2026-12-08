package com.hq.service;

import com.hq.entity.Apply;
import com.hq.mapper.ApplyMapper;
import com.hq.mapper.BookingMapper;
import com.hq.mapper.MerchantMapper;
import com.hq.mapper.ReviewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 策划师数据看板：把四张表的关键数字汇总成一个 Map */
@Service
public class DashboardServiceImpl implements DashboardService {
    @Autowired private MerchantMapper merchantMapper;
    @Autowired private BookingMapper bookingMapper;
    @Autowired private ApplyMapper applyMapper;
    @Autowired private ReviewMapper reviewMapper;

    @Override
    public Map<String, Object> getDashboard() {
        Map<String, Object> map = new HashMap<>();

        // 服务商与预算（来自 merchant 表）
        Map<String, Object> budget = merchantMapper.getBudgetStats();
        map.put("merchantCount", budget.get("totalCount"));
        map.put("totalBudget", budget.get("totalPrice"));
        map.put("bookableCount", budget.get("bookableCount"));
        map.put("categoryStats", merchantMapper.getCategoryStats());

        // 预约数据（来自 booking 表）
        map.put("bookingCount", bookingMapper.findAll().size());
        map.put("pendingBookings", bookingMapper.findByStatus("pending").size());

        // 待审批服务商申请（来自 apply 表，Java 里过滤 pending）
        int pendingApplies = 0;
        List<Apply> applies = applyMapper.findAll();
        for (Apply a : applies) {
            if ("pending".equals(a.getStatus())) pendingApplies++;
        }
        map.put("pendingApplies", pendingApplies);

        // 评价数据（来自 review 表）
        map.put("reviewCount", reviewMapper.countAll());
        map.put("avgScore", reviewMapper.avgAll());

        return map;
    }
}
