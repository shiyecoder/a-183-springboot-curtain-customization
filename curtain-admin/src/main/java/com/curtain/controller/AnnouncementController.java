package com.curtain.controller;

import com.curtain.common.PageResult;
import com.curtain.common.Result;
import com.curtain.entity.Announcement;
import com.curtain.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 系统公告控制器
 */
@RestController
@RequestMapping("/api/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    /** 分页查询公告列表 */
    @GetMapping("")
    public Result<PageResult<Announcement>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status) {
        return Result.success(announcementService.getList(pageNum, pageSize, title, status));
    }

    /** 根据ID查询公告 */
    @GetMapping("/{id}")
    public Result<Announcement> getById(@PathVariable Long id) {
        return Result.success(announcementService.getById(id));
    }

    /** 新增公告 */
    @PostMapping
    public Result<?> add(@RequestBody Announcement announcement, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        announcement.setPublisherId(userId);
        announcementService.add(announcement);
        return Result.success("新增成功");
    }

    /** 更新公告 */
    @PutMapping
    public Result<?> update(@RequestBody Announcement announcement) {
        announcementService.update(announcement);
        return Result.success("更新成功");
    }

    /** 删除公告 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        announcementService.delete(id);
        return Result.success("删除成功");
    }

    /** 更新公告状态（发布/撤回） */
    @PutMapping("/status")
    public Result<?> updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        announcementService.updateStatus(id, status);
        return Result.success("状态更新成功");
    }
}
