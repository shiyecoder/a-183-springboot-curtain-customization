package com.curtain.service;

import com.curtain.common.PageResult;
import com.curtain.entity.Announcement;
import com.curtain.mapper.AnnouncementMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 公告服务类
 */
@Service
public class AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    /** 分页查询公告列表 */
    public PageResult<Announcement> getList(int pageNum, int pageSize, String title, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Announcement> list = announcementMapper.selectList(title, status);
        PageInfo<Announcement> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /** 根据ID查询公告 */
    public Announcement getById(Long id) {
        return announcementMapper.selectById(id);
    }

    /** 新增公告 */
    public void add(Announcement announcement) {
        announcementMapper.insert(announcement);
    }

    /** 更新公告 */
    public void update(Announcement announcement) {
        announcementMapper.update(announcement);
    }

    /** 删除公告 */
    public void delete(Long id) {
        announcementMapper.deleteById(id);
    }

    /** 更新公告状态（发布/撤回） */
    public void updateStatus(Long id, Integer status) {
        announcementMapper.updateStatus(id, status);
    }
}
