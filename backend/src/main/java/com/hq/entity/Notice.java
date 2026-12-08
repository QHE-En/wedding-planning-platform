package com.hq.entity;

/**
 * 站内消息实体：对应 notice 表
 * 审批结果、预约结果等事件都会生成一条消息通知对应的人
 */
public class Notice {
    private int id;           // 消息编号（自增主键）
    private String account;   // 接收人账号
    private String title;     // 消息标题
    private String content;   // 消息正文
    private int isRead;       // 0=未读 / 1=已读
    private String createTime;// 生成时间

    // 无参构造：MyBatis 反射创建对象时必须要有
    public Notice() {}

    // 便捷构造：业务代码里发消息直接用 new Notice(接收人, 标题, 内容)
    public Notice(String account, String title, String content) {
        this.account = account;
        this.title = title;
        this.content = content;
    }

    @Override
    public String toString() {
        return "Notice{id=" + id + ", account='" + account + '\'' +
                ", title='" + title + '\'' + ", content='" + content + '\'' +
                ", isRead=" + isRead + ", createTime='" + createTime + '\'' + '}';
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public int getIsRead() { return isRead; }
    public void setIsRead(int isRead) { this.isRead = isRead; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
}
