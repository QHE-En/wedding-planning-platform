package com.hq.entity;

/**
 * 服务评价实体：对应 review 表
 * 新人给服务商打分（1~5 星）并写评语，服务商详情可展示评分
 */
public class Review {
    private int id;          // 评价编号
    private String account;  // 评价人账号
    private String mid;      // 被评价的服务商编号
    private int score;       // 评分 1~5
    private String comment;  // 评语
    private String createTime;

    public Review() {}

    @Override
    public String toString() {
        return "Review{id=" + id + ", account='" + account + '\'' +
                ", mid='" + mid + '\'' + ", score=" + score +
                ", comment='" + comment + '\'' + '}';
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }
    public String getMid() { return mid; }
    public void setMid(String mid) { this.mid = mid; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
}
