package com.hq.service;

import com.hq.entity.Guide;
import com.hq.mapper.GuideMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/** 流程业务实现：纯查询，没有写操作 */
@Service
public class GuideServiceImpl implements GuideService {
    @Autowired private GuideMapper guideMapper;

    @Override
    public List<Guide> all() {
        return guideMapper.findAll();
    }

    @Override
    public List<Guide> byPhase(String phase) {
        return guideMapper.findByPhase(phase == null ? "" : phase);
    }
}
