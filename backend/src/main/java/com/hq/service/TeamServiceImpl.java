package com.hq.service;

import com.hq.entity.Merchant;
import com.hq.mapper.MerchantMapper;
import com.hq.mapper.ScheduleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

/**
 * 选团队业务实现
 *
 * 满档判定口径（与四层校验完全一致，复用 occupiedCount / restCount）：
 *   三个自然时段【上午 / 下午 / 晚上】逐一判断：
 *     - 被 booked / locked 占用（含全天占用）→ 该时段不可约
 *     - 当天是休息日（rest）→ 三个时段全不可约
 *   三个时段全部不可约 = 满档 full=true
 *
 * 关键点：这里的"可约"判断和真正发起邀约时 ScheduleService.check 用的是
 * 同一组 Mapper 方法，所以页面显示"可约"的时段，发起邀约不会被四层校验挡下。
 */
@Service
public class TeamServiceImpl implements TeamService {
    @Autowired private MerchantMapper merchantMapper;
    @Autowired private ScheduleMapper scheduleMapper;

    // 参与判断的三个自然时段（"全天"由 occupiedCount 内部兼容，不重复列出）
    private static final String[] SLOTS = {"上午", "下午", "晚上"};

    @Override
    public List<Map<String, Object>> overview(String category, String weddingDate) {
        // 1. 取该分类所有"已合作"团队（停用/黑名单/待审核不对外展示）
        List<Merchant> teams = merchantMapper.search("", "已合作", category);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Merchant m : teams) {
            boolean isRest = scheduleMapper.restCount(m.getMid(), weddingDate) > 0;
            Map<String, Object> team = new LinkedHashMap<>();
            team.put("mid", m.getMid());
            team.put("name", m.getName());
            team.put("price", m.getPrice());
            team.put("image", m.getImage());
            team.put("intro", m.getIntro() == null ? "" : m.getIntro());
            team.put("holidayRate", m.getHolidayRate());

            // 逐时段判断忙闲
            List<Map<String, Object>> slots = new ArrayList<>();
            int freeCount = 0;
            String firstFree = "";
            for (String slot : SLOTS) {
                boolean occupied = scheduleMapper.occupiedCount(m.getMid(), weddingDate, slot, 0) > 0;
                boolean free = !isRest && !occupied;
                Map<String, Object> sm = new LinkedHashMap<>();
                sm.put("slot", slot);
                sm.put("free", free);
                sm.put("label", isRest ? "休息" : (occupied ? "已约满" : "可约"));
                slots.add(sm);
                if (free) { freeCount++; if (firstFree.isEmpty()) firstFree = slot; }
            }
            boolean full = (freeCount == 0);
            team.put("slots", slots);
            team.put("freeCount", freeCount);
            team.put("firstFree", firstFree);
            team.put("full", full);
            team.put("fullReason", isRest ? "当天休息" : (full ? "三个时段均已约满" : ""));
            result.add(team);
        }
        // 未满档的排前面，其次按可约时段多、价格低排序——新人一眼看到还能选谁
        result.sort((a, b) -> {
            boolean fa = (Boolean) a.get("full"), fb = (Boolean) b.get("full");
            if (fa != fb) return fa ? 1 : -1;
            int ca = (Integer) a.get("freeCount"), cb = (Integer) b.get("freeCount");
            if (ca != cb) return cb - ca;
            return Double.compare((Double) a.get("price"), (Double) b.get("price"));
        });
        return result;
    }

    @Override
    public List<Map<String, Object>> alternatives(String category, String weddingDate, String excludeMid) {
        List<Map<String, Object>> all = overview(category, weddingDate);
        List<Map<String, Object>> alts = new ArrayList<>();
        for (Map<String, Object> t : all) {
            if (Boolean.TRUE.equals(t.get("full"))) continue;          // 满档的不推荐
            if (excludeMid != null && excludeMid.equals(t.get("mid"))) continue; // 排除当前团队
            alts.add(t);
            if (alts.size() >= 5) break;                               // 最多推 5 家
        }
        return alts;
    }

    @Override
    public List<String> freeDates(String mid, String start, String end) {
        // 1. 查区间内该团队全部档期，按日期归组
        List<Map<String, Object>> records = scheduleMapper.byMidAndRange(mid, start, end);
        Map<String, Set<String>> occupiedByDate = new HashMap<>(); // 日期 -> 被占时段集合
        Set<String> restDates = new HashSet<>();
        for (Map<String, Object> r : records) {
            String dt = String.valueOf(r.get("dt"));
            String slot = String.valueOf(r.get("timeSlot"));
            String status = String.valueOf(r.get("status"));
            if ("rest".equals(status)) { restDates.add(dt); continue; }
            if ("booked".equals(status) || "locked".equals(status)) {
                occupiedByDate.computeIfAbsent(dt, k -> new HashSet<>()).add(slot);
            }
        }

        // 2. 逐日判断：休息日不可约；"全天"被占不可约；三个时段全占不可约
        List<String> free = new ArrayList<>();
        LocalDate d = LocalDate.parse(start);
        LocalDate last = LocalDate.parse(end);
        while (!d.isAfter(last)) {
            String dt = d.toString();
            boolean ok;
            if (restDates.contains(dt)) {
                ok = false;
            } else {
                Set<String> occupied = occupiedByDate.getOrDefault(dt, Collections.emptySet());
                // occupiedCount 口径：全天占用与任意时段互斥
                if (occupied.contains("全天")) {
                    ok = false;
                } else {
                    ok = false;
                    for (String slot : SLOTS) {
                        if (!occupied.contains(slot)) { ok = true; break; }
                    }
                }
            }
            if (ok) free.add(dt);
            d = d.plusDays(1);
        }
        return free;
    }
}
