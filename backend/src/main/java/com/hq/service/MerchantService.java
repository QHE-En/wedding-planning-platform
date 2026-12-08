package com.hq.service;

import com.hq.entity.Merchant;

import java.util.List;
import java.util.Map;

/**
 * 婚礼服务商业务接口
 */
public interface MerchantService {
    List<Merchant> getAll();

    Merchant getById(String mid);

    // 名称 + 档期 + 分类组合搜索
    List<Merchant> search(String name, String status, String category);

    // 分页搜索：返回 list / total / pages / page
    Map<String, Object> searchPage(String name, String status, String category, int page, int pageSize);

    boolean addMerchant(Merchant merchant);

    boolean updateMerchant(Merchant merchant);

    boolean deleteMerchant(String mid);

    Map<String, Object> getBudgetStats();

    // 按服务分类统计预算
    List<Map<String, Object>> getCategoryStats();

    List<String> getDistinctCategories();

    // 商家自助改店铺资料（不改编号和审核状态）
    boolean updateOwnShop(String mid, String name, double price, String image,
                          String phone, String intro, String address, int holidayRate);
}
