package com.curtain.mapper;

import com.curtain.entity.FabricMaterial;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 面料材质Mapper接口
 */
public interface MaterialMapper {

    /** 查询材质列表（带条件） */
    List<FabricMaterial> selectList(@Param("name") String name,
                                    @Param("texture") String texture,
                                    @Param("status") Integer status);

    /** 根据ID查询材质 */
    FabricMaterial selectById(@Param("id") Long id);

    /** 新增材质 */
    int insert(FabricMaterial material);

    /** 更新材质 */
    int update(FabricMaterial material);

    /** 更新库存数量 */
    int updateStockQuantity(@Param("id") Long id, @Param("stockQuantity") Integer stockQuantity);

    /** 删除材质 */
    int deleteById(@Param("id") Long id);

    /** 查询所有启用的材质（用于下拉选择） */
    List<FabricMaterial> selectAllEnabled();
}
