package com.hq.entity;

/**
 * 婚礼筹备流程实体：对应 guide 表
 * 给第一次结婚的新人看的"该做什么"清单，按 stepNo 排成时间轴
 * category 字段指向平台里的服务商分类，前端点"去挑选"可跳到资源库并自动筛选
 */
public class Guide {
    private int id;          // 主键
    private int stepNo;      // 第几步（1~10，时间轴顺序）
    private String phase;    // 阶段：筹备期 / 临近期 / 婚礼当天
    private String title;    // 事项标题，如"预订婚宴酒店"
    private String advance;  // 建议提前时间，如"提前10个月"
    private String category; // 对应的服务商分类；空字符串表示无需在平台预订
    private String detail;   // 这一步具体做什么
    private String tip;      // 温馨提示

    public Guide() {}

    @Override
    public String toString() {
        return "Guide{id=" + id + ", stepNo=" + stepNo + ", phase='" + phase + '\'' +
                ", title='" + title + '\'' + ", advance='" + advance + '\'' +
                ", category='" + category + '\'' + '}';
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getStepNo() { return stepNo; }
    public void setStepNo(int stepNo) { this.stepNo = stepNo; }
    public String getPhase() { return phase; }
    public void setPhase(String phase) { this.phase = phase; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAdvance() { return advance; }
    public void setAdvance(String advance) { this.advance = advance; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public String getTip() { return tip; }
    public void setTip(String tip) { this.tip = tip; }
}
