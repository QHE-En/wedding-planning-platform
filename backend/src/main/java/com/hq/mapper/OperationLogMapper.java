package com.hq.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/** 操作日志数据访问 */
@Mapper
public interface OperationLogMapper {
    List<Map<String, Object>> all();
    int add(@Param("operator") String operator, @Param("action") String action,
            @Param("detail") String detail);
}
