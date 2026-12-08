package com.hq.mapper;

import com.hq.entity.Merchant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 商家（婚礼服务商）数据访问接口
 * 对应任务书功能 3~7：新增、删除、修改、查询、搜索
 */
@Mapper
public interface MerchantMapper {
    // 查询全部商家
    List<Merchant> getAll();

    // 按编号查询（修改前回填表单用）
    Merchant getById(String mid);

    // 组合搜索：名称模糊 + 状态 + 服务分类，空条件由动态 SQL 忽略
    List<Merchant> search(@Param("name") String name,
                          @Param("status") String status,
                          @Param("category") String category);

    // 分页搜索：offset 起始行，size 每页条数
    List<Merchant> searchPage(@Param("name") String name,
                              @Param("status") String status,
                              @Param("category") String category,
                              @Param("offset") int offset,
                              @Param("size") int size);

    // 满足搜索条件的总条数，前端据此算总页数
    int countSearch(@Param("name") String name,
                    @Param("status") String status,
                    @Param("category") String category);

    // 新增商家
    int addMerchant(Merchant merchant);

    // 修改商家（按编号定位）
    int updateMerchant(Merchant merchant);

    // 按编号删除商家
    int deleteMerchant(String mid);

    // 预算总览：商家总数、预算合计、各档期数量
    Map<String, Object> getBudgetStats();

    // 按服务分类统计预算（婚礼预算规划页核心）
    List<Map<String, Object>> getCategoryStats();

    // 查询所有服务分类（供筛选下拉框）
    List<String> getDistinctCategories();

    // ===== 方案新增：审核 / 黑名单 / 停用 / 价格区间 =====

    // 商家审核：通过→已合作，驳回→已驳回
    int audit(@Param("mid") String mid, @Param("status") String status);

    // 加入/移出黑名单
    int setBlacklist(@Param("mid") String mid, @Param("blacklist") boolean blacklist);

    // 停用商家（有业务关联时只能停用，不物理删除）
    int stopMerchant(@Param("mid") String mid);

    // 商家是否还关联未结束的业务（邀约非 done/cancelled/rejected）
    int hasActiveBusiness(@Param("mid") String mid);

    // 价格区间筛选（资源库按价格过滤）
    List<Merchant> searchByPrice(@Param("min") double min, @Param("max") double max);

    // 商家自助修改店铺资料（不含编号和状态）
    int updateOwnShop(@Param("mid") String mid, @Param("name") String name,
                      @Param("price") double price, @Param("image") String image,
                      @Param("phone") String phone, @Param("intro") String intro,
                      @Param("address") String address, @Param("holidayRate") int holidayRate);
}
