package com.hq.mapper;

import com.hq.entity.UserInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户数据访问接口：只声明方法，SQL 写在 resources/mapper/UserInfoMapper.xml
 * @Mapper 注解让 MyBatis 扫描器自动生成实现类（动态代理），无需手写 impl
 */
@Mapper
public interface UserInfoMapper {
    // 登录：按账号 + 密码查询，查到记录说明登录成功
    List<UserInfo> doLogin(UserInfo userInfo);

    // 注册查重：按账号查用户，已存在则不允许注册
    List<UserInfo> findByAccount(String account);

    // 注册：插入一条新用户记录
    int register(UserInfo userInfo);

    // 查询用户角色（planner / couple / provider），供前端判断权限
    String getRole(String account);

    // 查询服务商账号关联的店铺编号（merchant 自助管理用，其他人返回 null）
    String getMid(String account);

    // ===== 账号安全与个人中心 =====
    UserInfo findOne(@Param("account") String account);

    // 登录失败次数 +1
    int incrFailCount(@Param("account") String account);

    // 登录成功后清零失败次数
    int resetFailCount(@Param("account") String account);

    // 临时锁定账号
    int lockAccount(@Param("account") String account);

    // 解锁账号
    int unlockAccount(@Param("account") String account);

    // 改密码 / 改资料
    int updatePassword(@Param("account") String account, @Param("password") String password);
    int updateProfile(@Param("account") String account, @Param("nickname") String nickname,
                      @Param("phone") String phone);

    // 账号+手机号匹配（忘记密码）
    int matchPhone(@Param("account") String account, @Param("phone") String phone);

    // ===== 管理员用户管理 =====
    java.util.List<Map<String, Object>> allUsers();
}
