package com.curtain.service;

import com.curtain.common.PageResult;
import com.curtain.entity.SysRole;
import com.curtain.mapper.RoleMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色服务类
 * 处理角色管理和菜单分配的业务逻辑
 */
@Service
public class RoleService {

    @Autowired
    private RoleMapper roleMapper;

    /**
     * 分页查询角色列表
     */
    public PageResult<SysRole> getList(int pageNum, int pageSize, String roleName, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysRole> list = roleMapper.selectList(roleName, status);
        PageInfo<SysRole> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询角色
     */
    public SysRole getById(Long id) {
        return roleMapper.selectById(id);
    }

    /**
     * 新增角色
     */
    public void add(SysRole role) {
        roleMapper.insert(role);
    }

    /**
     * 更新角色
     */
    public void update(SysRole role) {
        roleMapper.update(role);
    }

    /**
     * 删除角色
     */
    @Transactional
    public void delete(Long id) {
        roleMapper.deleteRoleMenuByRoleId(id);
        roleMapper.deleteById(id);
    }

    /**
     * 为角色分配菜单
     * @param roleId 角色ID
     * @param menuIds 菜单ID数组
     */
    @Transactional
    public void assignMenus(Long roleId, Long[] menuIds) {
        // 先删除角色的所有菜单关联
        roleMapper.deleteRoleMenuByRoleId(roleId);
        // 再批量插入新的菜单关联
        if (menuIds != null && menuIds.length > 0) {
            for (Long menuId : menuIds) {
                roleMapper.insertRoleMenu(roleId, menuId);
            }
        }
    }

    /**
     * 查询角色已分配的菜单ID列表
     */
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return roleMapper.selectMenuIdsByRoleId(roleId);
    }

    /**
     * 查询所有启用的角色（用于下拉选择）
     */
    public List<SysRole> getAllEnabled() {
        return roleMapper.selectAllEnabled();
    }
}
