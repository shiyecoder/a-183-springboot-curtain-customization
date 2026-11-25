package com.curtain.mapper;

import com.curtain.entity.Announcement;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 公告Mapper接口
 */
public interface AnnouncementMapper {

    /** 查询公告列表（带条件） */
    List<Announcement> selectList(@Param("title") String title, @Param("status") Integer status);

    /** 根据ID查询公告 */
    Announcement selectById(@Param("id") Long id);

    /** 新增公告 */
    int insert(Announcement announcement);

    /** 更新公告 */
    int update(Announcement announcement);

    /** 删除公告 */
    int deleteById(@Param("id") Long id);

    /** 更新公告状态 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
