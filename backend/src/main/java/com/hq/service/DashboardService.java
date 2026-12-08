package com.hq.service;

import java.util.Map;

/** 策划师数据看板业务接口 */
public interface DashboardService {
    // 汇总平台各项数据，一次返回给看板页面
    Map<String, Object> getDashboard();
}
