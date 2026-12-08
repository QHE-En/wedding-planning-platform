package com.hq.entity;

/**
 * 用户实体类：对应 userInfo 表
 * 三类角色：admin 系统管理员 / planner+couple 普通用户 / merchant 入驻商家
 * failCount 连续输错密码次数；locked 0正常 1已锁定
 */
public class UserInfo {
    private String account;
    private String password;
    private String phone;
    private String nickname;
    private String role;
    private String mid;
    private int failCount;
    private int locked;

    @Override
    public String toString() {
        return "UserInfo{account='" + account + "', nickname='" + nickname +
                "', role='" + role + "', locked=" + locked + '}';
    }

    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getMid() { return mid; }
    public void setMid(String mid) { this.mid = mid; }
    public int getFailCount() { return failCount; }
    public void setFailCount(int failCount) { this.failCount = failCount; }
    public int getLocked() { return locked; }
    public void setLocked(int locked) { this.locked = locked; }
}
