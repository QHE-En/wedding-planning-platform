package com.hq.mapper;

import com.hq.entity.Apply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 服务商申请的数据访问接口：只声明方法，SQL 全部写在 ApplyMapper.xml
 * @Mapper 让 MyBatis 自动生成实现类，不需要手写 impl
 */
@Mapper
public interface ApplyMapper {
    // 提交申请：插入一条 pending 状态的记录
    int submit(Apply apply);

    // 按账号查申请：用于查重、查审批进度
    List<Apply> findByAccount(@Param("account") String account);

    // 查询所有申请：策划师的审批列表
    List<Apply> findAll();

    // 通过申请：把状态从 pending 改成 approved
    int approve(@Param("account") String account);

    // 驳回申请：把状态从 pending 改成 rejected
    int reject(@Param("account") String account);

    // 生成下一个店铺编号（m013、m014...），通过审批时给服务商自动建店铺用
    String getNextMid();

    // 审批通过时：把申请记录复制成正式用户（role=provider）并关联新店铺
    int createUserFromApply(@Param("account") String account, @Param("mid") String mid);

    // 审批通过时：自动创建服务商自己的店铺条目（初始报价 0，登录后完善）
    int createMerchantFromApply(@Param("account") String account, @Param("mid") String mid);

    // 检查正式用户表里是否已经有这个账号（防止重复授权）
    int accountExistsInUser(@Param("account") String account);
}
