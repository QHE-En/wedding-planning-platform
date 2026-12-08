package com.hq.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/** 服务分类数据访问（管理员维护） */
@Mapper
public interface CategoryMapper {
    List<Map<String, Object>> all();
    int add(@Param("name") String name);
    int update(@Param("id") int id, @Param("name") String name);
    int delete(@Param("id") int id);
}
