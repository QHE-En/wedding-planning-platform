package com.hq.mapper;

import com.hq.entity.Merchant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 婚礼方案数据访问接口 */
@Mapper
public interface PlanItemMapper {
    // 加入方案（重复加入由主键拦住）
    int add(@Param("account") String account, @Param("mid") String mid);

    // 从方案移除
    int remove(@Param("account") String account, @Param("mid") String mid);

    // 我的方案：直接联表查出服务商完整信息，前端不用再逐个请求
    List<Merchant> findMerchantsByAccount(@Param("account") String account);

    // 方案总预算
    Double totalBudget(@Param("account") String account);

    // 方案条目数
    int count(@Param("account") String account);
}
