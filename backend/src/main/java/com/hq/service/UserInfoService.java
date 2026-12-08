package com.hq.service;

/**
 * 用户业务接口
 * 登录结果：ok 成功 / wrong 密码错 / locked 已锁定 / failcount 连续错误达上限被临时锁定
 */
public interface UserInfoService {
    String login(String account, String password);

    boolean register(String account, String password, String phone);
    String getRole(String account);
    String getMid(String account);

    // 个人中心
    // 修改资料：nickname / phone
    String updateProfile(String account, String nickname, String phone);
    // 修改密码：先校验旧密码，返回 ok / wrongold / fail
    String changePassword(String account, String oldPwd, String newPwd);
    // 忘记密码：账号+手机号匹配后重置，返回 ok / mismatch
    String resetPassword(String account, String phone, String newPwd);
    // 查询用户基本信息（昵称/手机/角色）
    com.hq.entity.UserInfo profile(String account);
}
