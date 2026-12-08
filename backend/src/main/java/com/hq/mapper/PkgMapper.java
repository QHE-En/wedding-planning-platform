package com.hq.mapper;

import com.hq.entity.Pkg;
import com.hq.entity.PkgItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/** 套餐数据访问接口，SQL 在 PkgMapper.xml */
@Mapper
public interface PkgMapper {
    // 上架套餐列表，按档次排序（经济→精选→尊享）
    List<Pkg> findAll();

    // 按编号查单个套餐
    Pkg findById(@Param("id") int id);

    // 某套餐的明细列表（含服务分类，便于前端展示）
    List<Map<String, Object>> findItems(@Param("packageId") int packageId);

    // 套餐单买合计：明细 singlePrice 求和，用于核对与计算优惠
    double sumSinglePrice(@Param("packageId") int packageId);
}
