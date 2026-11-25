package com.curtain.mapper;

import com.curtain.entity.CurtainCategory;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 窗帘分类Mapper接口
 */
public interface CategoryMapper {

    /** 查询分类列表（带条件） */
    List<CurtainCategory> selectList(@Param("name") String name, @Param("status") Integer status);

    /** 根据ID查询分类 */
    CurtainCategory selectById(@Param("id") Long id);

    /** 新增分类 */
    int insert(CurtainCategory category);

    /** 更新分类 */
    int update(CurtainCategory category);

    /** 删除分类 */
    int deleteById(@Param("id") Long id);

    /** 查询所有启用的分类（用于下拉选择） */
    List<CurtainCategory> selectAllEnabled();
}
