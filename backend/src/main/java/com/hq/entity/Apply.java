package com.hq.entity;

/**
 * 服务商授权申请实体：对应数据库 apply 表的一行记录
 * 服务商注册时先写进这张表，等婚礼策划师（planner）审批通过后，
 * 才由 Service 把账号写入正式的 userInfo 表（role=provider）
 */
public class Apply {
    private String account;   // 申请账号（主键，审批通过后成为正式登录账号）
    private String password;  // 申请密码（审批通过后沿用，服务商用它登录）
    private String phone;     // 联系电话
    private String company;   // 服务商名称，如「美恋婚礼摄影」
    private String category;  // 服务分类，如「婚纱摄影」「婚礼策划」
    private String applyTime; // 申请时间（datetime 用 String 接收，如 2026-12-08 10:30:00）
    private String status;    // 审批状态：pending 待审批 / approved 已通过 / rejected 已驳回

    /** toString：方便调试时看清申请内容 */
    @Override
    public String toString() {
        return "Apply{" +
                "account='" + account + '\'' +
                ", password='" + password + '\'' +
                ", phone='" + phone + '\'' +
                ", company='" + company + '\'' +
                ", category='" + category + '\'' +
                ", applyTime='" + applyTime + '\'' +
                ", status='" + status + '\'' +
                '}';
    }

    // ===== getter / setter：MyBatis 按这些方法和字段名做映射 =====
    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getApplyTime() { return applyTime; }
    public void setApplyTime(String applyTime) { this.applyTime = applyTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
