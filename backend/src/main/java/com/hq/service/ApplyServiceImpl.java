package com.hq.service;

import com.hq.entity.Apply;
import com.hq.entity.Notice;
import com.hq.entity.UserInfo;
import com.hq.mapper.ApplyMapper;
import com.hq.mapper.NoticeMapper;
import com.hq.mapper.UserInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 服务商授权申请的业务实现
 * @Service 让 Spring 父容器扫描并管理这个 Bean
 * 审批通过要写四张表（userInfo / merchant / apply / notice），必须用 @Transactional 保证同成功同失败
 */
@Service
public class ApplyServiceImpl implements ApplyService {
    // 自动注入申请表的 Mapper 代理对象
    @Autowired
    private ApplyMapper applyMapper;
    // 注入用户 Mapper：既要查重，也要校验操作者角色
    @Autowired
    private UserInfoMapper userInfoMapper;
    // 注入消息 Mapper：审批结果要通知服务商本人
    @Autowired
    private NoticeMapper noticeMapper;

    /** 提交申请：先查重（正式用户表 + 申请表都没有这个账号）再插入 */
    @Override
    @Transactional
    public String submit(String account, String password, String phone, String company, String category) {
        if (userInfoMapper.findByAccount(account).size() > 0) {
            return "duplicate"; // 已是正式用户，不能再申请
        }
        if (applyMapper.findByAccount(account).size() > 0) {
            return "duplicate"; // 已申请过（待审批/通过/驳回），不能重复提交
        }
        Apply apply = new Apply();
        apply.setAccount(account);
        apply.setPassword(password);
        apply.setPhone(phone);
        apply.setCompany(company);
        apply.setCategory(category);
        return applyMapper.submit(apply) > 0 ? "ok" : "fail";
    }

    @Override
    public List<Apply> findAll(String operator) {
        if (!"planner".equals(userInfoMapper.getRole(operator))) {
            return null; // 控制器会把它变成空数组 []
        }
        return applyMapper.findAll();
    }

    @Override
    public String getStatus(String account) {
        List<Apply> list = applyMapper.findByAccount(account);
        return list.isEmpty() ? "none" : list.get(0).getStatus();
    }

    /**
     * 通过申请（核心方法）：
     * 校验操作者 → 校验申请状态 → 自动建店铺 → 写正式用户表 → 发通知 → 改申请状态
     */
    @Override
    @Transactional
    public String approve(String account, String operator) {
        // 1. 权限校验：只有婚礼策划师能审批
        if (!"planner".equals(userInfoMapper.getRole(operator))) {
            return "noauth";
        }
        // 2. 申请必须存在
        List<Apply> list = applyMapper.findByAccount(account);
        if (list.isEmpty()) {
            return "noapply";
        }
        // 3. 只有 pending 的申请能处理，防止重复点击
        if (!"pending".equals(list.get(0).getStatus())) {
            return "wrongstatus";
        }
        // 4. 正式用户表不能已经有这个账号
        if (applyMapper.accountExistsInUser(account) > 0) {
            return "duplicate";
        }
        // 5. 生成店铺编号（当前最大 m013 → 新申请拿到 m014）
        String mid = applyMapper.getNextMid();
        // 6. 自动建店铺：服务商登录后可以在「我的店铺」管理这一条
        applyMapper.createMerchantFromApply(account, mid);
        // 7. 写入正式用户表（role=provider，关联 mid），此时服务商才真正能登录
        applyMapper.createUserFromApply(account, mid);
        // 8. 站内通知：告诉服务商账号已生效、店铺编号是多少
        noticeMapper.add(new Notice(account, "授权申请已通过",
                "你的服务商授权申请已通过。店铺编号 " + mid + " 已创建，请用申请账号登录并完善店铺信息。"));
        // 9. 标记申请已通过
        applyMapper.approve(account);
        return "true";
    }

    /** 驳回申请：不建店铺、不写正式用户表，只改状态并发通知 */
    @Override
    @Transactional
    public String reject(String account, String operator) {
        if (!"planner".equals(userInfoMapper.getRole(operator))) {
            return "noauth";
        }
        List<Apply> list = applyMapper.findByAccount(account);
        if (list.isEmpty()) {
            return "noapply";
        }
        if (!"pending".equals(list.get(0).getStatus())) {
            return "wrongstatus";
        }
        applyMapper.reject(account);
        noticeMapper.add(new Notice(account, "授权申请未通过",
                "你的服务商授权申请未通过审核，可更换账号重新提交申请。"));
        return "true";
    }
}
