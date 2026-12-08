package com.hq.service;

import com.hq.entity.Booking;
import com.hq.entity.Merchant;
import com.hq.entity.Notice;
import com.hq.entity.WeddingProject;
import com.hq.mapper.BookingMapper;
import com.hq.mapper.MerchantMapper;
import com.hq.mapper.NoticeMapper;
import com.hq.mapper.WeddingProjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 邀约业务实现：四层校验 → 生成邀约 → 档期临时锁定 → 商家处理 → 档期流转 → 通知
 *
 * 档期释放的全部场景都在这里闭环：
 *   商家拒绝 → releaseByInvitation
 *   用户取消 → releaseByInvitation
 *   超时未处理 → ScheduleService.expireLocks
 *   项目完成/取消 → WeddingProjectService 里 releaseByProject
 */
@Service
public class BookingServiceImpl implements BookingService {
    @Autowired private BookingMapper bookingMapper;
    @Autowired private MerchantMapper merchantMapper;
    @Autowired private NoticeMapper noticeMapper;
    @Autowired private WeddingProjectMapper projectMapper;
    @Autowired private ScheduleService scheduleService;

    /** 发起邀约：先四层校验，通过后生成邀约并锁定档期 */
    @Override
    @Transactional
    public String invite(int projectId, String mid, String weddingDate, String timeSlot,
                         String startSlot, String endSlot, double expectPrice,
                         String message, String operator) {
        // 1. 项目存在性 + 归属校验（只有项目主人能发邀约）
        WeddingProject p = projectMapper.findById(projectId);
        if (p == null) return "notfound";
        if (!p.getAccount().equals(operator)) return "noauth";
        // 2. 只有草稿状态能发起邀约；已发起的要走"取消全部邀约"流程
        if (!"draft".equals(p.getStatus())) return "wrongstatus";

        String slot = (timeSlot == null || timeSlot.trim().isEmpty()) ? "全天" : timeSlot.trim();

        // 3. 查重
        if (bookingMapper.exists(projectId, mid, weddingDate, slot) > 0) return "duplicate";

        // 4.【四层校验】由档期服务集中处理
        String check = scheduleService.check(mid, weddingDate, slot, projectId);
        if (!"ok".equals(check)) return check;

        // 5. 写邀约记录（pending 待商家确认）
        Booking b = new Booking();
        b.setProjectId(projectId);
        b.setAccount(operator);
        b.setMid(mid);
        b.setWeddingDate(weddingDate);
        b.setTimeSlot(slot);
        b.setStartSlot(startSlot == null ? slot : startSlot);
        b.setEndSlot(endSlot == null ? slot : endSlot);
        b.setExpectPrice(expectPrice);
        b.setMessage(message == null ? "" : message);
        if (bookingMapper.add(b) <= 0) return "fail";
        // 新增后拿到自增 id（MyBatis 会回填到 b.id）
        int inviteId = b.getId();

        // 6. 档期临时锁定（48 小时）
        scheduleService.lock(mid, weddingDate, slot, inviteId);

        // 7. 项目状态流转为 pending 待商家确认
        projectMapper.updateStatus(projectId, "pending");

        // 8. 通知商家来接单，通知用户已提交
        Merchant m = merchantMapper.getById(mid);
        String name = (m == null) ? mid : m.getName();
        noticeMapper.add(new Notice(mid, "收到新邀约",
                "用户 " + operator + " 邀约「" + name + "」" + weddingDate + " " + slot
                        + "，请在 48 小时内处理"));
        noticeMapper.add(new Notice(operator, "邀约已提交",
                "你邀约的「" + name + "」" + weddingDate + " " + slot
                        + " 已提交，等待商家确认"));
        return "ok";
    }

    @Override
    public List<Booking> myList(String account) { return bookingMapper.findByAccount(account); }

    @Override
    public List<Booking> byMid(String mid) { return bookingMapper.findByMid(mid); }

    @Override
    public List<Booking> allList() { return bookingMapper.findAll(); }

    @Override
    public List<Map<String, Object>> byProject(int projectId) {
        return bookingMapper.detailByProject(projectId);
    }

    /** 商家接受邀约：档期正式占用，项目进入筹备中 */
    @Override
    @Transactional
    public String accept(int id, String operatorMid) {
        Booking b = bookingMapper.findById(id);
        if (b == null) return "notfound";
        // 商家只能处理发给自己的邀约
        if (bookingMapper.belongsToMerchant(id, operatorMid) == 0) return "noauth";
        if (!"pending".equals(b.getStatus())) return "wrongstatus";

        // 再次确认档期没被别人占（防止锁定期间被管理员释放后被别的单抢走）
        String check = scheduleService.check(b.getMid(), b.getWeddingDate(),
                b.getTimeSlot(), b.getProjectId());
        if (!"ok".equals(check) && !"overlap".equals(check)) {
            // overlap 是自己项目的其他邀约，可接受；其他冲突则拒绝
            noticeMapper.add(new Notice(operatorMid, "档期异常",
                    "邀约 " + id + " 档期已变化，请先联系平台管理员"));
            return "conflict";
        }

        bookingMapper.updateStatus(id, "accepted");
        // 档期由临时锁定改为正式占用
        scheduleService.occupy(id, b.getMid(), b.getWeddingDate(), b.getTimeSlot());

        // 至少一条邀约被接受 → 项目进入筹备中
        WeddingProject p = projectMapper.findById(b.getProjectId());
        if (p != null && "pending".equals(p.getStatus())) {
            projectMapper.updateStatus(p.getId(), "preparing");
        }

        Merchant m = merchantMapper.getById(b.getMid());
        String name = (m == null) ? b.getMid() : m.getName();
        noticeMapper.add(new Notice(b.getAccount(), "邀约已接受",
                "你邀约的「" + name + "」" + b.getWeddingDate() + " " + b.getTimeSlot()
                        + " 已被商家接受，项目进入筹备中"));
        return "true";
    }

    /** 商家拒绝邀约：必须写理由，档期恢复空闲 */
    @Override
    @Transactional
    public String reject(int id, String operatorMid, String reason) {
        Booking b = bookingMapper.findById(id);
        if (b == null) return "notfound";
        if (bookingMapper.belongsToMerchant(id, operatorMid) == 0) return "noauth";
        if (!"pending".equals(b.getStatus())) return "wrongstatus";
        if (reason == null || reason.trim().isEmpty()) return "needreason";

        bookingMapper.rejectWithReason(id, reason.trim());
        // 档期恢复空闲，可以被其他用户预约
        scheduleService.releaseByInvitation(id);

        Merchant m = merchantMapper.getById(b.getMid());
        String name = (m == null) ? b.getMid() : m.getName();
        noticeMapper.add(new Notice(b.getAccount(), "邀约被拒绝",
                "你邀约的「" + name + "」" + b.getWeddingDate() + " 未通过，原因：" + reason.trim()));
        return "true";
    }

    /** 用户主动取消未处理的邀约：档期立刻释放 */
    @Override
    @Transactional
    public String cancel(int id, String operator) {
        Booking b = bookingMapper.findById(id);
        if (b == null) return "notfound";
        if (bookingMapper.belongsTo(id, operator) == 0) return "noauth";
        if (!"pending".equals(b.getStatus())) return "wrongstatus";

        bookingMapper.updateStatus(id, "cancelled");
        scheduleService.releaseByInvitation(id);
        noticeMapper.add(new Notice(b.getAccount(), "邀约已取消",
                "你取消了对商家 " + b.getMid() + " 的邀约，档期已释放"));
        return "true";
    }

    /** 超时未处理：扫描过期锁定，作废邀约并释放档期 */
    @Override
    @Transactional
    public List<Integer> expire() {
        return scheduleService.expireLocks();
    }
}
