package com.hq.mapper;

import com.hq.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 评价数据访问接口 */
@Mapper
public interface ReviewMapper {
    // 新增评价
    int add(Review review);

    // 某服务商收到的评价
    List<Review> findByMid(@Param("mid") String mid);

    // 我写过的评价
    List<Review> findByAccount(@Param("account") String account);

    // 查重：同一账号对同一服务商只能评一次
    int exists(@Param("account") String account, @Param("mid") String mid);

    // 平均分
    Double avgScore(@Param("mid") String mid);

    // 评价条数
    int countByMid(@Param("mid") String mid);

    // 全平台评价总数与平均分（策划师数据看板用）
    int countAll();
    Double avgAll();
}
