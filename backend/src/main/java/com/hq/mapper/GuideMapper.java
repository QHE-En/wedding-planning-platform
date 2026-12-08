package com.hq.mapper;

import com.hq.entity.Guide;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/** 婚礼筹备流程数据访问接口，SQL 在 GuideMapper.xml */
@Mapper
public interface GuideMapper {
    // 查全部流程步骤，按 stepNo 升序（时间轴顺序）
    List<Guide> findAll();

    // 按阶段筛选：筹备期 / 临近期 / 婚礼当天；phase 为空表示不筛选
    List<Guide> findByPhase(String phase);
}
