package com.hq.service;

import com.hq.entity.Merchant;
import com.hq.mapper.MerchantMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 婚礼服务商业务实现 */
@Service
public class MerchantServiceImpl implements MerchantService {
    @Autowired
    private MerchantMapper merchantMapper;

    @Override
    public List<Merchant> getAll() {
        return merchantMapper.getAll();
    }

    @Override
    public Merchant getById(String mid) {
        return merchantMapper.getById(mid);
    }

    @Override
    public List<Merchant> search(String name, String status, String category) {
        return merchantMapper.search(name, status, category);
    }

    /** 分页搜索：一次返回列表、总条数、总页数、当前页 */
    @Override
    public Map<String, Object> searchPage(String name, String status, String category, int page, int pageSize) {
        int offset = (page - 1) * pageSize; // 第 1 页从 0 行开始
        int total = merchantMapper.countSearch(name, status, category);
        Map<String, Object> result = new HashMap<>();
        result.put("list", merchantMapper.searchPage(name, status, category, offset, pageSize));
        result.put("total", total);
        result.put("pages", (int) Math.ceil(total * 1.0 / pageSize));
        result.put("page", page);
        return result;
    }

    /** 新增：先查编号是否已存在，避免主键冲突 */
    @Override
    public boolean addMerchant(Merchant merchant) {
        if (merchantMapper.getById(merchant.getMid()) != null) {
            return false;
        }
        return merchantMapper.addMerchant(merchant) > 0;
    }

    @Override
    public boolean updateMerchant(Merchant merchant) {
        return merchantMapper.updateMerchant(merchant) > 0;
    }

    @Override
    public boolean deleteMerchant(String mid) {
        return merchantMapper.deleteMerchant(mid) > 0;
    }

    @Override
    public Map<String, Object> getBudgetStats() {
        return merchantMapper.getBudgetStats();
    }

    @Override
    public List<Map<String, Object>> getCategoryStats() {
        return merchantMapper.getCategoryStats();
    }

    @Override
    public List<String> getDistinctCategories() {
        return merchantMapper.getDistinctCategories();
    }

    @Override
    public boolean updateOwnShop(String mid, String name, double price, String image,
                                 String phone, String intro, String address, int holidayRate) {
        return merchantMapper.updateOwnShop(mid, name, price, image, phone, intro, address, holidayRate) > 0;
    }
}
