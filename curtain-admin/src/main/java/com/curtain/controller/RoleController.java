package com.curtain.controller;

import com.curtain.common.PageResult;
import com.curtain.common.Result;
import com.curtain.entity.SysRole;
import com.curtain.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    /** 分页查询角色列表 */
    @GetMapping("")
    public Result<PageResult<SysRole>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Integer status) {
        PageResult<SysRole> result = roleService.getList(pageNum, pageSize, roleName, status);
        return Result.success(result);
    }

    /** 查询所有启用角色（用于下拉选择） */
    @GetMapping("/all")
    public Result<List<SysRole>> all() {
        return Result.success(roleService.getAllEnabled());
    }

    /** 根据ID查询角色 */
    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable Long id) {
        return Result.success(roleService.getById(id));
    }

    /** 新增角色 */
    @PostMapping
    public Result<?> add(@RequestBody SysRole role) {
        roleService.add(role);
        return Result.success("新增成功");
    }

    /** 更新角色 */
    @PutMapping
    public Result<?> update(@RequestBody SysRole role) {
        roleService.update(role);
        return Result.success("更新成功");
    }

    /** 删除角色 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.success("删除成功");
    }

    /** 为角色分配菜单 */
    @PostMapping("/assignMenus")
    public Result<?> assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.valueOf(params.get("roleId").toString());
        List<Integer> menuIdList = (List<Integer>) params.get("menuIds");
        Long[] menuIds = menuIdList.stream().map(Long::valueOf).toArray(Long[]::new);
        roleService.assignMenus(roleId, menuIds);
        return Result.success("菜单分配成功");
    }

    /** 查询角色已分配的菜单ID */
    @GetMapping("/menuIds/{roleId}")
    public Result<List<Long>> getMenuIds(@PathVariable Long roleId) {
        return Result.success(roleService.getMenuIdsByRoleId(roleId));
    }
}
