package com.curtain.controller;

import com.curtain.common.PageResult;
import com.curtain.common.Result;
import com.curtain.entity.Inventory;
import com.curtain.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 库存管理控制器
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    /** 分页查询库存列表 */
    @GetMapping("")
    public Result<PageResult<Inventory>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String itemName,
            @RequestParam(required = false) Integer itemType,
            @RequestParam(required = false) Integer status) {
        return Result.success(inventoryService.getList(pageNum, pageSize, itemName, itemType, status));
    }

    /** 根据ID查询库存 */
    @GetMapping("/{id}")
    public Result<Inventory> getById(@PathVariable Long id) {
        return Result.success(inventoryService.getById(id));
    }

    /** 新增库存 */
    @PostMapping
    public Result<?> add(@RequestBody Inventory inventory) {
        inventoryService.add(inventory);
        return Result.success("新增成功");
    }

    /** 更新库存 */
    @PutMapping
    public Result<?> update(@RequestBody Inventory inventory) {
        inventoryService.update(inventory);
        return Result.success("更新成功");
    }

    /** 删除库存 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        inventoryService.delete(id);
        return Result.success("删除成功");
    }
}
