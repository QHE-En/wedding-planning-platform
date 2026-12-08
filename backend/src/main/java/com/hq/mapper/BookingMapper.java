package com.hq.mapper;

import com.hq.entity.Booking;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/** 邀约数据访问接口，SQL 在 BookingMapper.xml */
@Mapper
public interface BookingMapper {
    // 新增邀约
    int add(Booking b);

    // 我的邀约（新人视角）
    List<Booking> findByAccount(@Param("account") String account);

    // 某商家收到的邀约（商家工作台）
    List<Booking> findByMid(@Param("mid") String mid);

    // 全部邀约（管理员）
    List<Booking> findAll();

    // 按状态筛选
    List<Booking> findByStatus(@Param("status") String status);

    Booking findById(@Param("id") int id);

    // 某项目的全部邀约（档期重叠校验用）
    List<Booking> findByProject(@Param("projectId") int projectId);

    // 项目详情：带商家名的邀约列表
    List<Map<String, Object>> detailByProject(@Param("projectId") int projectId);

    // 校验邀约归属：操作者是不是发起人
    int belongsTo(@Param("id") int id, @Param("account") String account);

    // 校验邀约是否属于某商家（商家只能处理自己的邀约）
    int belongsToMerchant(@Param("id") int id, @Param("mid") String mid);

    // 更新状态：accepted / rejected / cancelled / done
    int updateStatus(@Param("id") int id, @Param("status") String status);

    // 商家拒绝时写理由
    int rejectWithReason(@Param("id") int id, @Param("reason") String reason);

    // 查重：同一项目同一商家同一天同一时段不能重复邀约
    int exists(@Param("projectId") int projectId, @Param("mid") String mid,
               @Param("weddingDate") String weddingDate, @Param("timeSlot") String timeSlot);

    // 统计某项目已接受的邀约数（判断是否进入筹备中）
    int countAccepted(@Param("projectId") int projectId);
}
