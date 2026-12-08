package com.hq.service;

import com.hq.entity.Pkg;
import com.hq.mapper.PkgMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 套餐业务实现：把"单买合计 / 套餐价 / 省多少 / 几折"算好交给前端
 * 原价以明细实时求和为准（sumSinglePrice），不用套餐表里的冗余字段，避免对不上
 */
@Service
public class PkgServiceImpl implements PkgService {
    @Autowired private PkgMapper pkgMapper;

    @Override
    public List<Map<String, Object>> list() {
        List<Pkg> pkgs = pkgMapper.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Pkg p : pkgs) {
            result.add(buildSummary(p));
        }
        return result;
    }

    @Override
    public Map<String, Object> detail(int id) {
        Pkg p = pkgMapper.findById(id);
        if (p == null) {
            return null;
        }
        Map<String, Object> map = buildSummary(p);
        // 明细列表：逐项展示单项价值和对应服务商
        map.put("items", pkgMapper.findItems(id));
        return map;
    }

    /** 把套餐对象转成带优惠信息的 Map */
    private Map<String, Object> buildSummary(Pkg p) {
        Map<String, Object> m = new HashMap<>();
        // 单买合计以明细求和为准，保证"原价 = 各项之和"永远成立
        double original = pkgMapper.sumSinglePrice(p.getId());
        double saved = original - p.getPackagePrice();
        // 折扣 = 套餐价 / 原价 * 10，如 12800/15359*10 ≈ 8.3 折
        double discount = original > 0 ? Math.round(p.getPackagePrice() / original * 100) / 10.0 : 10.0;

        m.put("id", p.getId());
        m.put("name", p.getName());
        m.put("category", p.getCategory());
        m.put("image", p.getImage());
        m.put("feature", p.getFeature());
        m.put("originalPrice", original);
        m.put("packagePrice", p.getPackagePrice());
        m.put("saved", saved);
        m.put("discount", discount);
        m.put("itemCount", pkgMapper.findItems(p.getId()).size());
        return m;
    }
}
