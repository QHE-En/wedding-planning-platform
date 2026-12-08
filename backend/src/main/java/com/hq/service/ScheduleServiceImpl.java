package com.hq.service;

import com.hq.entity.Booking;
import com.hq.entity.Merchant;
import com.hq.entity.Schedule;
import com.hq.mapper.BookingMapper;
import com.hq.mapper.MerchantMapper;
import com.hq.mapper.ScheduleMapper;
import com.hq.mapper.UserInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 档期业务实现：四层校验 + 锁定/占用/释放全流转
 *
 * 四层校验顺序（任意一层不通过立即终止）：
 *   ① 目标商家该日期时段是否已被占用（booked/locked，全天与半天互斥）
 *   ② 是否商家休息日
 *   ③ 同一婚礼项目内同一商家是否存在时段重叠
 *   ④ 商家是否处于停用 / 黑名单 / 待审核 / 已驳回状态
 */
@Service
public class ScheduleServiceImpl implements ScheduleService {
    @Autowired private ScheduleMapper scheduleMapper;
    @Autowired private MerchantMapper merchantMapper;
    @Autowired private BookingMapper bookingMapper;
    @Autowired private UserInfoMapper userInfoMapper;

    @Override
    public String check(String mid, String weddingDate, String timeSlot, int excludeProjectId) {
        // ① 档期占用校验（excludeId 传 0 = 不排除任何档期记录）
        if (scheduleMapper.occupiedCount(mid, weddingDate, timeSlot, 0) > 0) {
            return "occupied";
        }
        // ② 休息日校验
        if (scheduleMapper.restCount(mid, weddingDate) > 0) {
            return "rest";
        }
        // ③ 同一项目内同一商家时段重叠校验
        // 查该项目所有邀约，若同商家同日期且时段重叠（含全天）则拦截
        List<Booking> existed = bookingMapper.findByProject(excludeProjectId);
        for (Booking b : existed) {
            if (!mid.equals(b.getMid()) || !weddingDate.equals(b.getWeddingDate())) continue;
            if (!"cancelled".equals(b.getStatus()) && !"rejected".equals(b.getStatus())) {
                String s1 = b.getTimeSlot() == null ? "全天" : b.getTimeSlot();
                if (s1.equals(timeSlot) || s1.equals("全天") || "全天".equals(timeSlot)) {
                    return "overlap";
                }
            }
        }
        // ④ 商家状态校验：只有"已合作"才能被预约
        Merchant m = merchantMapper.getById(mid);
        if (m == null || !"已合作".equals(m.getStatus())) {
            return "stopped";
        }
        return "ok";
    }

    @Override
    @Transactional
    public void lock(String mid, String weddingDate, String timeSlot, int invitationId) {
        scheduleMapper.lockSlot(mid, weddingDate, timeSlot, invitationId);
    }

    @Override
    @Transactional
    public void occupy(int invitationId, String mid, String weddingDate, String timeSlot) {
        Schedule s = scheduleMapper.findSlot(mid, weddingDate, timeSlot);
        if (s != null) {
            scheduleMapper.occupySlot(s.getId(), invitationId);
        } else {
            // 兜底：档期记录不存在时补一条并直接置为占用
            scheduleMapper.lockSlot(mid, weddingDate, timeSlot, invitationId);
            Schedule s2 = scheduleMapper.findSlot(mid, weddingDate, timeSlot);
            if (s2 != null) scheduleMapper.occupySlot(s2.getId(), invitationId);
        }
    }

    @Override
    @Transactional
    public void releaseByInvitation(int invitationId) {
        scheduleMapper.releaseByInvitation(invitationId);
    }

    @Override
    @Transactional
    public void releaseByProject(int projectId) {
        scheduleMapper.releaseByProject(projectId);
    }

    @Override
    @Transactional
    public String forceRelease(int scheduleId, String operator) {
        if (!"admin".equals(userInfoMapper.getRole(operator))) return "noauth";
        scheduleMapper.forceRelease(scheduleId);
        return "true";
    }

    @Override
    @Transactional
    public String setRestDay(String mid, String weddingDate) {
        scheduleMapper.setRestDay(mid, weddingDate);
        // 若当天没有任何空闲槽位可改（完全没有记录），补插一条全天休息日
        Schedule full = scheduleMapper.findSlot(mid, weddingDate, "全天");
        if (full == null) {
            scheduleMapper.lockSlot(mid, weddingDate, "全天", 0); // 先建槽位
            scheduleMapper.setRestDay(mid, weddingDate);          // 刚建的 free 改成 rest
        }
        return "true";
    }

    @Override
    @Transactional
    public String clearRestDay(String mid, String weddingDate) {
        scheduleMapper.clearRestDay(mid, weddingDate);
        return "true";
    }

    @Override
    @Transactional
    public List<Integer> expireLocks() {
        List<Schedule> expired = scheduleMapper.findExpiredLocks();
        List<Integer> ids = new ArrayList<>();
        for (Schedule s : expired) {
            // 档期恢复空闲
            scheduleMapper.forceRelease(s.getId());
            // 对应邀约作废
            if (s.getInvitationId() > 0) {
                bookingMapper.updateStatus(s.getInvitationId(), "cancelled");
                ids.add(s.getInvitationId());
            }
        }
        return ids;
    }

    @Override
    public List<Map<String, Object>> calendar(String start, String end, String mid) {
        return scheduleMapper.calendar(start, end, mid == null ? "" : mid);
    }

    @Override
    public List<Map<String, Object>> byMid(String mid) {
        return scheduleMapper.findByMid(mid);
    }
}
