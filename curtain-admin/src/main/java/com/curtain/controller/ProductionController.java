package com.curtain.controller;

import com.curtain.common.PageResult;
import com.curtain.common.Result;
import com.curtain.entity.ProductionTask;
import com.curtain.service.ProductionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 生产任务控制器
 */
@RestController
@RequestMapping("/api/production")
public class ProductionController {

    @Autowired
    private ProductionService productionService;

    /** 分页查询生产任务列表 */
    @GetMapping("")
    public Result<PageResult<ProductionTask>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String taskNo,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String assignedTo) {
        return Result.success(productionService.getList(pageNum, pageSize, taskNo, status, assignedTo));
    }

    /** 根据ID查询生产任务 */
    @GetMapping("/{id}")
    public Result<ProductionTask> getById(@PathVariable Long id) {
        return Result.success(productionService.getById(id));
    }

    /** 新增生产任务 */
    @PostMapping
    public Result<?> add(@RequestBody ProductionTask task) {
        productionService.add(task);
        return Result.success("新增成功");
    }

    /** 更新生产任务 */
    @PutMapping
    public Result<?> update(@RequestBody ProductionTask task) {
        productionService.update(task);
        return Result.success("更新成功");
    }

    /** 删除生产任务 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        productionService.delete(id);
        return Result.success("删除成功");
    }
}
