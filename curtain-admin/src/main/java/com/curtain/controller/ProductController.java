package com.curtain.controller;

import com.curtain.common.PageResult;
import com.curtain.common.Result;
import com.curtain.entity.CurtainProduct;
import com.curtain.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 窗帘产品控制器
 */
@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    /** 分页查询产品列表 */
    @GetMapping("")
    public Result<PageResult<CurtainProduct>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        return Result.success(productService.getList(pageNum, pageSize, name, categoryId, status));
    }

    /** 查询所有上架产品（下拉选择用） */
    @GetMapping("/all")
    public Result<List<CurtainProduct>> all() {
        return Result.success(productService.getAllEnabled());
    }

    /** 根据ID查询产品 */
    @GetMapping("/{id}")
    public Result<CurtainProduct> getById(@PathVariable Long id) {
        return Result.success(productService.getById(id));
    }

    /** 新增产品 */
    @PostMapping
    public Result<?> add(@RequestBody CurtainProduct product) {
        productService.add(product);
        return Result.success("新增成功");
    }

    /** 更新产品 */
    @PutMapping
    public Result<?> update(@RequestBody CurtainProduct product) {
        productService.update(product);
        return Result.success("更新成功");
    }

    /** 删除产品 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.success("删除成功");
    }
}
