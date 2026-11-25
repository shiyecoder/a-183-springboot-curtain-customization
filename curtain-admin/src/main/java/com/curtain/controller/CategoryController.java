package com.curtain.controller;

import com.curtain.common.PageResult;
import com.curtain.common.Result;
import com.curtain.entity.CurtainCategory;
import com.curtain.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 窗帘分类控制器
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /** 分页查询分类列表 */
    @GetMapping("")
    public Result<PageResult<CurtainCategory>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        return Result.success(categoryService.getList(pageNum, pageSize, name, status));
    }

    /** 查询所有启用分类（下拉选择用） */
    @GetMapping("/all")
    public Result<List<CurtainCategory>> all() {
        return Result.success(categoryService.getAllEnabled());
    }

    /** 根据ID查询分类 */
    @GetMapping("/{id}")
    public Result<CurtainCategory> getById(@PathVariable Long id) {
        return Result.success(categoryService.getById(id));
    }

    /** 新增分类 */
    @PostMapping
    public Result<?> add(@RequestBody CurtainCategory category) {
        categoryService.add(category);
        return Result.success("新增成功");
    }

    /** 更新分类 */
    @PutMapping
    public Result<?> update(@RequestBody CurtainCategory category) {
        categoryService.update(category);
        return Result.success("更新成功");
    }

    /** 删除分类 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success("删除成功");
    }
}
