package com.hq.service;

import com.hq.entity.Merchant;
import com.hq.entity.Notice;
import com.hq.mapper.BookingMapper;
import com.hq.mapper.CategoryMapper;
import com.hq.mapper.MerchantMapper;
import com.hq.mapper.NoticeMapper;
import com.hq.mapper.OperationLogMapper;
import com.hq.mapper.UserInfoMapper;
import com.hq.mapper.WeddingProjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 管理员后台业务实现：
 * 商家审核 / 黑名单 / 逻辑停用删除 / 分类 / 用户禁用 / 日志
 * 每个关键操作都写操作日志（方案要求保存操作人和时间）
 */
@Service
public class AdminServiceImpl implements AdminService {
    @Autowired private MerchantMapper merchantMapper;
    @Autowired private CategoryMapper categoryMapper;
    @Autowired private UserInfoMapper userInfoMapper;
    @Autowired private WeddingProjectMapper projectMapper;
    @Autowired private BookingMapper bookingMapper;
    @Autowired private OperationLogMapper logMapper;
    @Autowired private NoticeMapper noticeMapper;

    /** 权限校验：只有 admin 能操作后台 */
    private boolean isAdmin(String operator) {
        return "admin".equals(userInfoMapper.getRole(operator));
    }

    @Override
    @Transactional
    public String auditMerchant(String mid, String result, String operator) {
        if (!isAdmin(operator)) return "noauth";
        String status = "pass".equals(result) ? "已合作" : "已驳回";
        merchantMapper.audit(mid, status);
        logMapper.add(operator, "商家审核", "商家 " + mid + " 审核结果：" + status);
        noticeMapper.add(new Notice(mid, "商家审核结果", "你的商家资料审核结果：" + status));
        return "true";
    }

    @Override
    @Transactional
    public String blacklist(String mid, boolean on, String operator) {
        if (!isAdmin(operator)) return "noauth";
        merchantMapper.setBlacklist(mid, on);
        logMapper.add(operator, "黑名单管理",
                "商家 " + mid + (on ? " 加入黑名单" : " 移出黑名单"));
        return "true";
    }

    @Override
    @Transactional
    public String deleteMerchant(String mid, String operator) {
        if (!isAdmin(operator)) return "noauth";
        // 方案规则：有未结束业务只停用，无业务才彻底删除
        if (merchantMapper.hasActiveBusiness(mid) > 0) {
            merchantMapper.stopMerchant(mid);
            logMapper.add(operator, "商家停用", "商家 " + mid + " 存在在办业务，执行停用（保留历史数据）");
            return "stopped";
        }
        merchantMapper.deleteMerchant(mid);
        logMapper.add(operator, "商家删除", "商家 " + mid + " 无关联业务，已彻底删除");
        return "deleted";
    }

    @Override
    @Transactional
    public String saveMerchant(Map<String, Object> f, String operator) {
        if (!isAdmin(operator)) return "noauth";
        Merchant m = new Merchant();
        m.setMid(String.valueOf(f.get("mid")));
        m.setName(String.valueOf(f.get("name")));
        m.setPrice(Double.parseDouble(String.valueOf(f.get("price"))));
        m.setImage(String.valueOf(f.getOrDefault("image", "💒")));
        m.setCategory(String.valueOf(f.getOrDefault("category", "婚礼策划")));
        m.setStatus(String.valueOf(f.getOrDefault("status", "待审核")));
        m.setHolidayRate(Integer.parseInt(String.valueOf(f.getOrDefault("holidayRate", "0"))));
        m.setPhone(String.valueOf(f.getOrDefault("phone", "")));
        m.setIntro(String.valueOf(f.getOrDefault("intro", "")));
        m.setAddress(String.valueOf(f.getOrDefault("address", "")));
        // 有则改、无则增（新增初始状态固定待审核）
        if (merchantMapper.getById(m.getMid()) != null) {
            merchantMapper.updateMerchant(m);
            logMapper.add(operator, "商家修改", "修改商家 " + m.getMid() + " 的资料");
        } else {
            merchantMapper.addMerchant(m);
            logMapper.add(operator, "商家新增", "新增商家 " + m.getMid() + "，初始状态待审核");
        }
        return "true";
    }

    @Override
    public List<Map<String, Object>> merchantList(String status) {
        // 用 search 查全部（status 空表示不筛）
        List<Merchant> list = merchantMapper.search("", status == null ? "" : status, "");
        java.util.List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (Merchant m : list) {
            Map<String, Object> row = new java.util.HashMap<>();
            row.put("mid", m.getMid()); row.put("name", m.getName());
            row.put("price", m.getPrice()); row.put("image", m.getImage());
            row.put("status", m.getStatus()); row.put("category", m.getCategory());
            row.put("holidayRate", m.getHolidayRate()); row.put("phone", m.getPhone());
            row.put("intro", m.getIntro()); row.put("address", m.getAddress());
            result.add(row);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> categories() { return categoryMapper.all(); }

    @Override
    @Transactional
    public String addCategory(String name, String operator) {
        if (!isAdmin(operator)) return "noauth";
        categoryMapper.add(name);
        logMapper.add(operator, "分类新增", "新增服务分类：" + name);
        return "true";
    }

    @Override
    @Transactional
    public String updateCategory(int id, String name, String operator) {
        if (!isAdmin(operator)) return "noauth";
        categoryMapper.update(id, name);
        logMapper.add(operator, "分类修改", "分类 " + id + " 改名为：" + name);
        return "true";
    }

    @Override
    @Transactional
    public String deleteCategory(int id, String operator) {
        if (!isAdmin(operator)) return "noauth";
        categoryMapper.delete(id);
        logMapper.add(operator, "分类删除", "删除分类 " + id);
        return "true";
    }

    @Override
    public List<Map<String, Object>> users() { return userInfoMapper.allUsers(); }

    @Override
    @Transactional
    public String disableUser(String account, boolean disable, String operator) {
        if (!isAdmin(operator)) return "noauth";
        if (disable) userInfoMapper.lockAccount(account);
        else userInfoMapper.unlockAccount(account);
        logMapper.add(operator, "用户禁用", "账号 " + account + (disable ? " 已禁用" : " 已解禁"));
        return "true";
    }

    @Override
    public List<Map<String, Object>> allProjects() { return toMaps(); }

    // 项目列表转 Map（供后台表格展示）
    private List<Map<String, Object>> toMaps() {
        List<Map<String, Object>> list = new java.util.ArrayList<>();
        for (com.hq.entity.WeddingProject p : projectMapper.findAll()) {
            Map<String, Object> m = new java.util.HashMap<>();
            m.put("id", p.getId()); m.put("account", p.getAccount()); m.put("name", p.getName());
            m.put("weddingDate", p.getWeddingDate()); m.put("address", p.getAddress());
            m.put("status", p.getStatus()); m.put("createTime", p.getCreateTime());
            list.add(m);
        }
        return list;
    }

    @Override
    public List<Map<String, Object>> allInvitations() {
        List<Map<String, Object>> list = new java.util.ArrayList<>();
        for (com.hq.entity.Booking b : bookingMapper.findAll()) {
            Map<String, Object> m = new java.util.HashMap<>();
            m.put("id", b.getId()); m.put("projectId", b.getProjectId());
            m.put("account", b.getAccount()); m.put("mid", b.getMid());
            m.put("weddingDate", b.getWeddingDate()); m.put("timeSlot", b.getTimeSlot());
            m.put("status", b.getStatus()); m.put("rejectReason", b.getRejectReason());
            list.add(m);
        }
        return list;
    }

    @Override
    public List<Map<String, Object>> logs() { return logMapper.all(); }
}
