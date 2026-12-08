package com.hq.mapper;

import com.hq.entity.ProjectMerchant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/** 项目商家数据访问接口（草稿阶段的意向商家） */
@Mapper
public interface ProjectMerchantMapper {
    // 加入意向商家（唯一键防重复）
    int add(@Param("projectId") int projectId, @Param("mid") String mid);

    // 移除意向商家
    int remove(@Param("projectId") int projectId, @Param("mid") String mid);

    // 项目内的商家列表（带商家名和分类）
    List<Map<String, Object>> findByProject(@Param("projectId") int projectId);

    // 判断某商家是否已在项目内
    int exists(@Param("projectId") int projectId, @Param("mid") String mid);
}
