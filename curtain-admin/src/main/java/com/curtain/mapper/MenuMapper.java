package com.curtain.mapper;

import com.curtain.entity.SysMenu;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 菜单Mapper接口
 * 定义菜单相关的数据库操作
 */
public interface MenuMapper {

    /** 查询所有菜单列表 */
    List<SysMenu> selectAll();

    /** 根据角色ID查询菜单列表 */
    List<SysMenu> selectByRoleId(@Param("roleId") Long roleId);

    /** 根据ID查询菜单 */
    SysMenu selectById(@Param("id") Long id);

    /** 新增菜单 */
    int insert(SysMenu menu);

    /** 更新菜单 */
    int update(SysMenu menu);

    /** 删除菜单 */
    int deleteById(@Param("id") Long id);

    /** 查询子菜单数量 */
    int selectChildCount(@Param("parentId") Long parentId);
}
