package com.hq.mapper;

import com.hq.entity.WeddingProject;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/** 婚礼项目数据访问接口 */
@Mapper
public interface WeddingProjectMapper {
    int add(WeddingProject p);

    // 我的项目列表（可按状态筛选，status 空表示全部）
    List<WeddingProject> findByAccount(@Param("account") String account,
                                       @Param("status") String status);

    // 全部项目（管理员视角）
    List<WeddingProject> findAll();

    WeddingProject findById(@Param("id") int id);

    // 校验项目归属：改项目前确认是不是本人的
    int belongsTo(@Param("id") int id, @Param("account") String account);

    // 草稿阶段可改日期/地点/预算；非草稿禁止直接改日期，由 Service 控制
    int updateDraft(@Param("id") int id, @Param("name") String name,
                    @Param("weddingDate") String weddingDate, @Param("address") String address,
                    @Param("budgetId") int budgetId);

    int updateStatus(@Param("id") int id, @Param("status") String status);

    // 项目详情：带出项目内商家列表和邀约列表
    Map<String, Object> detail(@Param("id") int id);
}
