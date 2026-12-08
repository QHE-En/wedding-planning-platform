package com.hq.service;

import com.hq.entity.Review;
import com.hq.mapper.ReviewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 评价业务实现 */
@Service
public class ReviewServiceImpl implements ReviewService {
    @Autowired
    private ReviewMapper reviewMapper;

    @Override
    public String add(String account, String mid, int score, String comment) {
        // 评分必须是 1~5 星
        if (score < 1 || score > 5) {
            return "invalid";
        }
        // 同一账号对同一服务商只能评一次
        if (reviewMapper.exists(account, mid) > 0) {
            return "duplicate";
        }
        Review r = new Review();
        r.setAccount(account);
        r.setMid(mid);
        r.setScore(score);
        r.setComment(comment == null ? "" : comment);
        return reviewMapper.add(r) > 0 ? "ok" : "fail";
    }

    @Override
    public List<Review> listByMid(String mid) { return reviewMapper.findByMid(mid); }

    @Override
    public List<Review> myList(String account) { return reviewMapper.findByAccount(account); }

    @Override
    public Map<String, Object> stats(String mid) {
        Map<String, Object> map = new HashMap<>();
        Double avg = reviewMapper.avgScore(mid);
        map.put("avg", avg == null ? 0 : avg);
        map.put("count", reviewMapper.countByMid(mid));
        return map;
    }
}
