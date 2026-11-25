package com.curtain.mapper;

import com.curtain.entity.SysRole;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 角色Mapper接口
 * 定义角色相关的数据库操作
 */
public interface RoleMapper {

    /** 查询所有角色列表（带条件） */
    List<SysRole> selectList(@Param("roleName") String roleName, @Param("status") Integer status);

    /** 根据ID查询角色 */
    SysRole selectById(@Param("id") Long id);

    /** 新增角色 */
    int insert(SysRole role);

    /** 更新角色 */
    int update(SysRole role);

    /** 删除角色 */
    int deleteById(@Param("id") Long id);

    /** 删除角色的所有菜单关联 */
    int deleteRoleMenuByRoleId(@Param("roleId") Long roleId);

    /** 批量插入角色菜单关联 */
    int insertRoleMenu(@Param("roleId") Long roleId, @Param("menuId") Long menuId);

    /** 查询角色已分配的菜单ID列表 */
    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);

    /** 查询所有启用的角色 */
    List<SysRole> selectAllEnabled();
}
