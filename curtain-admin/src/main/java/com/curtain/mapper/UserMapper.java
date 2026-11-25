package com.curtain.mapper;

import com.curtain.entity.SysUser;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 用户Mapper接口
 * 定义用户相关的数据库操作
 */
public interface UserMapper {

    /** 根据用户名查询用户 */
    SysUser selectByUsername(@Param("username") String username);

    /** 根据ID查询用户 */
    SysUser selectById(@Param("id") Long id);

    /** 查询用户列表（带条件） */
    List<SysUser> selectList(@Param("username") String username,
                             @Param("phone") String phone,
                             @Param("status") Integer status);

    /** 新增用户 */
    int insert(SysUser user);

    /** 更新用户 */
    int update(SysUser user);

    /** 删除用户 */
    int deleteById(@Param("id") Long id);

    /** 更新密码 */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /** 更新头像 */
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);

    /** 更新余额 */
    int updateBalance(@Param("id") Long id, @Param("balance") java.math.BigDecimal balance);

    /** 更新支付密码 */
    int updatePayPassword(@Param("id") Long id, @Param("payPassword") String payPassword);

    /** 查询用户总数 */
    int selectCount();

    /** 统计每月新增用户数 */
    List<java.util.Map<String, Object>> selectMonthlyCount();

    /** 插入用户角色关联 */
    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /** 删除用户角色关联 */
    int deleteUserRole(@Param("userId") Long userId);

    /** 查询用户的角色ID */
    Long selectUserRoleId(@Param("userId") Long userId);
}
