package com.hq.service;

import com.hq.entity.UserInfo;
import com.hq.mapper.UserInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户业务实现：登录失败计数 + 临时锁定 + 个人中心 + 密码安全
 */
@Service
public class UserInfoServiceImpl implements UserInfoService {
    @Autowired private UserInfoMapper userInfoMapper;

    /** 登录：密码正确且未锁定才放行；连续错 5 次临时锁定 */
    @Override
    @Transactional
    public String login(String account, String password) {
        UserInfo u = userInfoMapper.findOne(account);
        if (u == null) return "wrong";
        if (u.getLocked() == 1) return "locked";

        UserInfo q = new UserInfo();
        q.setAccount(account);
        q.setPassword(password);
        List<UserInfo> list = userInfoMapper.doLogin(q);
        if (list.size() > 0) {
            userInfoMapper.resetFailCount(account); // 成功清零失败次数
            return "ok";
        }
        // 密码错：失败次数 +1，达到 5 次锁定
        userInfoMapper.incrFailCount(account);
        UserInfo after = userInfoMapper.findOne(account);
        if (after.getFailCount() >= 5) {
            userInfoMapper.lockAccount(account);
            return "failcount";
        }
        return "wrong";
    }

    @Override
    @Transactional
    public boolean register(String account, String password, String phone) {
        if (userInfoMapper.findByAccount(account).size() > 0) return false;
        UserInfo u = new UserInfo();
        u.setAccount(account);
        u.setPassword(password);
        u.setPhone(phone);
        return userInfoMapper.register(u) > 0;
    }

    @Override
    public String getRole(String account) { return userInfoMapper.getRole(account); }

    @Override
    public String getMid(String account) { return userInfoMapper.getMid(account); }

    @Override
    @Transactional
    public String updateProfile(String account, String nickname, String phone) {
        return userInfoMapper.updateProfile(account, nickname, phone) > 0 ? "ok" : "fail";
    }

    /** 修改密码：先校验旧密码 */
    @Override
    @Transactional
    public String changePassword(String account, String oldPwd, String newPwd) {
        UserInfo q = new UserInfo();
        q.setAccount(account);
        q.setPassword(oldPwd);
        if (userInfoMapper.doLogin(q).isEmpty()) return "wrongold";
        userInfoMapper.updatePassword(account, newPwd);
        return "ok";
    }

    /** 忘记密码：账号+手机号匹配才能重置 */
    @Override
    @Transactional
    public String resetPassword(String account, String phone, String newPwd) {
        if (userInfoMapper.matchPhone(account, phone) == 0) return "mismatch";
        userInfoMapper.updatePassword(account, newPwd);
        userInfoMapper.unlockAccount(account); // 重置密码同时解锁
        return "ok";
    }

    @Override
    public UserInfo profile(String account) { return userInfoMapper.findOne(account); }
}
