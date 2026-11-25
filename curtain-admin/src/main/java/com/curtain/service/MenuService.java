package com.curtain.service;

import com.curtain.entity.SysMenu;
import com.curtain.mapper.MenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单服务类
 * 处理菜单管理的业务逻辑，包括菜单树构建
 */
@Service
public class MenuService {

    @Autowired
    private MenuMapper menuMapper;

    /**
     * 获取所有菜单的树形结构
     */
    public List<SysMenu> getMenuTree() {
        List<SysMenu> allMenus = menuMapper.selectAll();
        return buildTree(allMenus, 0L);
    }

    /**
     * 获取所有菜单列表（不构建树形，用于分配菜单时展示）
     */
    public List<SysMenu> getAll() {
        return menuMapper.selectAll();
    }

    /**
     * 根据角色ID获取菜单树
     */
    public List<SysMenu> getMenuTreeByRoleId(Long roleId) {
        List<SysMenu> menus = menuMapper.selectByRoleId(roleId);
        return buildTree(menus, 0L);
    }

    /**
     * 根据ID查询菜单
     */
    public SysMenu getById(Long id) {
        return menuMapper.selectById(id);
    }

    /**
     * 新增菜单
     */
    public void add(SysMenu menu) {
        menuMapper.insert(menu);
    }

    /**
     * 更新菜单
     */
    public void update(SysMenu menu) {
        menuMapper.update(menu);
    }

    /**
     * 删除菜单
     */
    public void delete(Long id) {
        // 检查是否有子菜单
        int childCount = menuMapper.selectChildCount(id);
        if (childCount > 0) {
            throw new RuntimeException("该菜单下有子菜单，无法删除");
        }
        menuMapper.deleteById(id);
    }

    /**
     * 构建菜单树形结构
     */
    private List<SysMenu> buildTree(List<SysMenu> menus, Long parentId) {
        return menus.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .peek(m -> m.setChildren(buildTree(menus, m.getId())))
                .collect(Collectors.toList());
    }
}
