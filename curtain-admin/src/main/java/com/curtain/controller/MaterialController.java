package com.curtain.controller;

import com.curtain.common.PageResult;
import com.curtain.common.Result;
import com.curtain.entity.FabricMaterial;
import com.curtain.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 面料材质控制器
 */
@RestController
@RequestMapping("/api/material")
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    /** 分页查询材质列表 */
    @GetMapping("")
    public Result<PageResult<FabricMaterial>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String texture,
            @RequestParam(required = false) Integer status) {
        return Result.success(materialService.getList(pageNum, pageSize, name, texture, status));
    }

    /** 查询所有启用材质（下拉选择用） */
    @GetMapping("/all")
    public Result<List<FabricMaterial>> all() {
        return Result.success(materialService.getAllEnabled());
    }

    /** 根据ID查询材质 */
    @GetMapping("/{id}")
    public Result<FabricMaterial> getById(@PathVariable Long id) {
        return Result.success(materialService.getById(id));
    }

    /** 新增材质 */
    @PostMapping
    public Result<?> add(@RequestBody FabricMaterial material) {
        materialService.add(material);
        return Result.success("新增成功");
    }

    /** 更新材质 */
    @PutMapping
    public Result<?> update(@RequestBody FabricMaterial material) {
        materialService.update(material);
        return Result.success("更新成功");
    }

    /** 删除材质 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        materialService.delete(id);
        return Result.success("删除成功");
    }
}
