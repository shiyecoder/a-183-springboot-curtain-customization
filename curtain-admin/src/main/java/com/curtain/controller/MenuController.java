package com.curtain.controller;

import com.curtain.common.Result;
import com.curtain.entity.SysMenu;
import com.curtain.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单管理控制器
 */
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    @Autowired
    private MenuService menuService;

    /** 获取菜单树形列表 */
    @GetMapping("/tree")
    public Result<List<SysMenu>> tree() {
        return Result.success(menuService.getMenuTree());
    }

    /** 获取所有菜单（平铺，用于树形选择） */
    @GetMapping("/all")
    public Result<List<SysMenu>> all() {
        return Result.success(menuService.getAll());
    }

    /** 根据ID查询菜单 */
    @GetMapping("/{id}")
    public Result<SysMenu> getById(@PathVariable Long id) {
        return Result.success(menuService.getById(id));
    }

    /** 新增菜单 */
    @PostMapping
    public Result<?> add(@RequestBody SysMenu menu) {
        menuService.add(menu);
        return Result.success("新增成功");
    }

    /** 更新菜单 */
    @PutMapping
    public Result<?> update(@RequestBody SysMenu menu) {
        menuService.update(menu);
        return Result.success("更新成功");
    }

    /** 删除菜单 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            menuService.delete(id);
            return Result.success("删除成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
