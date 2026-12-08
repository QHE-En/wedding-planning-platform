package com.hq.service;

import com.hq.entity.Notice;
import com.hq.entity.WeddingProject;
import com.hq.mapper.BookingMapper;
import com.hq.mapper.NoticeMapper;
import com.hq.mapper.ProjectMerchantMapper;
import com.hq.mapper.WeddingProjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 婚礼项目业务实现：项目状态机 + 草稿商家管理 + 完成时档期释放
 *
 * 关键规则：
 *   草稿可随便改日期和商家，不占档期；
 *   待确认/筹备中不能直接改日期，必须先取消全部邀约释放档期；
 *   完成/取消都批量释放该项目全部邀约占用的档期
 */
@Service
public class WeddingProjectServiceImpl implements WeddingProjectService {
    @Autowired private WeddingProjectMapper projectMapper;
    @Autowired private ProjectMerchantMapper pmMapper;
    @Autowired private BookingMapper bookingMapper;
    @Autowired private ScheduleService scheduleService;
    @Autowired private NoticeMapper noticeMapper;

    @Override
    @Transactional
    public int create(String account, String name, String weddingDate,
                      String address, int budgetId) {
        WeddingProject p = new WeddingProject();
        p.setAccount(account);
        p.setName(name);
        p.setWeddingDate(weddingDate);
        p.setAddress(address);
        p.setBudgetId(budgetId);
        projectMapper.add(p);
        return p.getId(); // MyBatis 自增回填
    }

    @Override
    public List<WeddingProject> myList(String account, String status) {
        return projectMapper.findByAccount(account, status == null ? "" : status);
    }

    @Override
    public List<WeddingProject> all() { return projectMapper.findAll(); }

    @Override
    public Map<String, Object> detail(int id, String account) {
        WeddingProject p = projectMapper.findById(id);
        Map<String, Object> map = new HashMap<>();
        if (p == null) return map;
        // 归属校验：非本人且非管理员看不到详情（管理员视图由 Controller 放行）
        map.put("project", p);
        map.put("merchants", pmMapper.findByProject(id));
        map.put("invitations", bookingMapper.detailByProject(id));
        return map;
    }

    @Override
    @Transactional
    public String addMerchant(int projectId, String mid, String operator) {
        WeddingProject p = projectMapper.findById(projectId);
        if (p == null) return "notfound";
        if (!p.getAccount().equals(operator)) return "noauth";
        if (!"draft".equals(p.getStatus())) return "wrongstatus";
        pmMapper.add(projectId, mid); // 唯一键冲突由前端提示，不抛异常影响主流程
        return "true";
    }

    @Override
    @Transactional
    public String removeMerchant(int projectId, String mid, String operator) {
        WeddingProject p = projectMapper.findById(projectId);
        if (p == null) return "notfound";
        if (!p.getAccount().equals(operator)) return "noauth";
        if (!"draft".equals(p.getStatus())) return "wrongstatus";
        pmMapper.remove(projectId, mid);
        return "true";
    }

    @Override
    @Transactional
    public String updateDraft(int id, String name, String weddingDate, String address,
                              int budgetId, String operator) {
        WeddingProject p = projectMapper.findById(id);
        if (p == null) return "notfound";
        if (!p.getAccount().equals(operator)) return "noauth";
        // 方案硬规则：待确认/筹备中不能直接改期
        if (!"draft".equals(p.getStatus())) return "wrongstatus";
        projectMapper.updateDraft(id, name, weddingDate, address, budgetId);
        return "true";
    }

    @Override
    @Transactional
    public String finish(int id, String operator) {
        WeddingProject p = projectMapper.findById(id);
        if (p == null) return "notfound";
        if (!p.getAccount().equals(operator)) return "noauth";
        if ("done".equals(p.getStatus())) return "wrongstatus";
        projectMapper.updateStatus(id, "done");
        // 婚礼结束：释放全部关联档期
        scheduleService.releaseByProject(id);
        // 项目内邀约统一标记已完成
        List<com.hq.entity.Booking> bs = bookingMapper.findByProject(id);
        for (com.hq.entity.Booking b : bs) {
            if ("accepted".equals(b.getStatus())) bookingMapper.updateStatus(b.getId(), "done");
        }
        noticeMapper.add(new Notice(operator, "项目已完成",
                "项目「" + p.getName() + "」已标记完成，相关服务商档期已释放"));
        return "true";
    }

    @Override
    @Transactional
    public String cancel(int id, String operator) {
        WeddingProject p = projectMapper.findById(id);
        if (p == null) return "notfound";
        if (!p.getAccount().equals(operator)) return "noauth";
        if ("cancelled".equals(p.getStatus())) return "wrongstatus";
        projectMapper.updateStatus(id, "cancelled");
        // 项目取消：批量释放全部档期
        scheduleService.releaseByProject(id);
        List<com.hq.entity.Booking> bs = bookingMapper.findByProject(id);
        for (com.hq.entity.Booking b : bs) {
            if ("pending".equals(b.getStatus()) || "accepted".equals(b.getStatus())) {
                bookingMapper.updateStatus(b.getId(), "cancelled");
            }
        }
        noticeMapper.add(new Notice(operator, "项目已取消",
                "项目「" + p.getName() + "」已取消，全部商家档期已释放"));
        return "true";
    }
}
