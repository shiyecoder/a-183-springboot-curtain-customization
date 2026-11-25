package com.curtain.mapper;

import com.curtain.entity.Inventory;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 库存Mapper接口
 */
public interface InventoryMapper {

    /** 查询库存列表（带条件） */
    List<Inventory> selectList(@Param("itemName") String itemName,
                                @Param("itemType") Integer itemType,
                                @Param("status") Integer status);

    /** 根据ID查询库存 */
    Inventory selectById(@Param("id") Long id);

    /** 根据名称和类型查询库存 */
    Inventory selectByNameAndType(@Param("itemName") String itemName, @Param("itemType") Integer itemType);

    /** 新增库存 */
    int insert(Inventory inventory);

    /** 更新库存 */
    int update(Inventory inventory);

    /** 更新库存数量 */
    int updateQuantity(@Param("id") Long id, @Param("quantity") Integer quantity);

    /** 删除库存 */
    int deleteById(@Param("id") Long id);

    /** 查询库存预警（当前库存低于最低库存的记录） */
    List<Map<String, Object>> selectWarningList();
}
