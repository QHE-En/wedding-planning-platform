package com.hq.mapper;

import com.hq.entity.Schedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/** 商家档期数据访问接口：冲突判断的核心 */
@Mapper
public interface ScheduleMapper {
    // 查某商家某天某时段的档期记录
    Schedule findSlot(@Param("mid") String mid,
                      @Param("weddingDate") String weddingDate,
                      @Param("timeSlot") String timeSlot);

    // 四层校验之一：该日期是否已被占用（booked/locked）；excludeId 用于排除自己
    int occupiedCount(@Param("mid") String mid,
                      @Param("weddingDate") String weddingDate,
                      @Param("timeSlot") String timeSlot,
                      @Param("excludeId") int excludeId);

    // 四层校验之二：该日期是否休息日
    int restCount(@Param("mid") String mid, @Param("weddingDate") String weddingDate);

    // 新增或更新档期为临时锁定
    int lockSlot(@Param("mid") String mid, @Param("weddingDate") String weddingDate,
                 @Param("timeSlot") String timeSlot, @Param("invitationId") int invitationId);

    // 档期改为已占用
    int occupySlot(@Param("id") int id, @Param("invitationId") int invitationId);

    // 释放档期：恢复空闲（按邀约编号）
    int releaseByInvitation(@Param("invitationId") int invitationId);

    // 批量释放某项目全部邀约占用的档期
    int releaseByProject(@Param("projectId") int projectId);

    // 管理员强制释放指定档期
    int forceRelease(@Param("id") int id);

    // 商家设置休息日：该日期所有时段置为 rest
    int setRestDay(@Param("mid") String mid, @Param("weddingDate") String weddingDate);

    // 取消休息日
    int clearRestDay(@Param("mid") String mid, @Param("weddingDate") String weddingDate);

    // 查超时未处理的临时锁定（lockExpire < now），供自动释放
    List<Schedule> findExpiredLocks();

    // 日历聚合：某月每天各商家的档期状态
    List<Map<String, Object>> calendar(@Param("start") String start,
                                       @Param("end") String end,
                                       @Param("mid") String mid);

    // 某商家的全部档期（商家工作台）
    List<Map<String, Object>> findByMid(@Param("mid") String mid);

    // 某分类全部团队在指定日期的档期（选团队页：一次查出同类所有团队忙闲）
    List<Map<String, Object>> byCategoryAndDate(@Param("category") String category,
                                                @Param("weddingDate") String weddingDate);

    // 某团队在日期区间内的全部档期（选团队页：看其他可约日期用）
    List<Map<String, Object>> byMidAndRange(@Param("mid") String mid,
                                            @Param("start") String start,
                                            @Param("end") String end);
}
